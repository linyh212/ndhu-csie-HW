import java.security.*;
import java.util.*;
import javax.xml.crypto.dsig.*;
import javax.xml.crypto.dsig.dom.*;
import javax.xml.crypto.dsig.spec.*;
import org.w3c.dom.*;

public class XmlSign extends Lab {
    static final String C14N=CanonicalizationMethod.EXCLUSIVE;
    static final XMLSignatureFactory FACTORY=XMLSignatureFactory.getInstance("DOM");
    // Bind the user's expected element to one unique same-document reference.
    static String reference(Document d,Element target,String scope,boolean create){
        require(Set.of("Element","Content","Document").contains(scope),"Select Content, Element or Document.");
        if(scope.equals("Document")) return "";
        if(create && !target.hasAttribute("Id")) target.setAttribute("Id","lab-"+UUID.randomUUID());
        String id=target.getAttribute("Id");
        require(id.matches("[A-Za-z_][A-Za-z0-9_.-]*"),"The target element must have a valid Id attribute.");
        NodeList all=d.getElementsByTagName("*");
        for(int i=0;i<all.getLength();i++){
            Element other=(Element)all.item(i);
            require(other==target || !id.equals(other.getAttribute("Id")),"Duplicate Id. Each Id must be unique.");
        }
        target.setIdAttribute("Id",true);
        return "#"+id;
    }
    static String children(String uri){return "//*[@Id='"+uri.substring(1)+"']/node()";}
    static void sign(Document d,Element target,String scope) throws Exception {
        require(d.getElementsByTagNameNS(DS,"Signature").getLength()==0,"Select an unsigned document.");
        String uri=reference(d,target,scope,true);
        List<Transform> transforms=new ArrayList<>();
        transforms.add(FACTORY.newTransform(Transform.ENVELOPED,(TransformParameterSpec)null));
        if(scope.equals("Content")){
            require(target.hasChildNodes(),"Cannot sign empty content.");
            var filter=new XPathType(children(uri),XPathType.Filter.INTERSECT);
            transforms.add(FACTORY.newTransform(Transform.XPATH2,new XPathFilter2ParameterSpec(List.of(filter))));
        }
        transforms.add(FACTORY.newTransform(C14N,(TransformParameterSpec)null));
        Reference ref=FACTORY.newReference(uri,FACTORY.newDigestMethod(DigestMethod.SHA256,null),transforms,null,null);
        var info=FACTORY.newSignedInfo(FACTORY.newCanonicalizationMethod(C14N,(C14NMethodParameterSpec)null),
                FACTORY.newSignatureMethod(SignatureMethod.RSA_SHA256,null),List.of(ref));
        var context=new DOMSignContext((PrivateKey)key("signer",true,true),d.getDocumentElement());
        context.setDefaultNamespacePrefix("ds");
        // The verifier uses the local public key, not an untrusted key from the XML.
        FACTORY.newXMLSignature(info,null).sign(context);
    }
    static boolean verify(Document d,Element target,String scope) throws Exception {
        NodeList list=d.getElementsByTagNameNS(DS,"Signature");
        require(list.getLength()==1 && list.item(0).getParentNode()==d.getDocumentElement(),"The root element must have exactly one Signature child.");
        String expected=reference(d,target,scope,false);
        var context=new DOMValidateContext((PublicKey)key("signer",false,false),list.item(0));
        context.setProperty("org.jcp.xml.dsig.secureValidation",Boolean.TRUE);
        XMLSignature signature=FACTORY.unmarshalXMLSignature(context);
        var info=signature.getSignedInfo();
        if(!SignatureMethod.RSA_SHA256.equals(info.getSignatureMethod().getAlgorithm())
            || !C14N.equals(info.getCanonicalizationMethod().getAlgorithm()) || info.getReferences().size()!=1) return false;
        Reference ref=info.getReferences().get(0);
        if(!expected.equals(ref.getURI()) || !DigestMethod.SHA256.equals(ref.getDigestMethod().getAlgorithm())) return false;
        List<Transform> ts=ref.getTransforms();
        boolean content=scope.equals("Content");
        if(ts.size()!=(content?3:2) || !Transform.ENVELOPED.equals(ts.get(0).getAlgorithm())
                || !C14N.equals(ts.get(ts.size()-1).getAlgorithm())) return false;
        if(content){
            if(!Transform.XPATH2.equals(ts.get(1).getAlgorithm())) return false;
            var filters=((XPathFilter2ParameterSpec)ts.get(1).getParameterSpec()).getXPathList();
            if(filters.size()!=1 || filters.get(0).getFilter()!=XPathType.Filter.INTERSECT
                    || !children(expected).equals(filters.get(0).getExpression())) return false;
        }
        return signature.validate(context);
    }
    public static void main(String[] args) throws Exception {launch(false,args);}
}
