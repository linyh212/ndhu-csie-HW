import java.io.*;
import java.security.*;
import java.security.spec.MGF1ParameterSpec;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import org.w3c.dom.*;

public class XmlEncrypt extends Lab {
    static final String X="http://www.w3.org/2001/04/xmlenc#", X11="http://www.w3.org/2009/xmlenc11#";
    static final String AES=X11+"aes256-gcm", RSA=X11+"rsa-oaep";
    static Element add(Element parent,String ns,String tag){
        Element child=parent.getOwnerDocument().createElementNS(ns,tag);
        parent.appendChild(child);return child;
    }
    static Element child(Element parent,String ns,String tag){
        Element result=null;
        for(Node n=parent.getFirstChild();n!=null;n=n.getNextSibling())
            if(ns.equals(n.getNamespaceURI()) && tag.equals(n.getLocalName())){
                require(result==null,"Duplicate element: "+tag); result=(Element)n;
            }
        require(result!=null,"Missing element: "+tag);return result;
    }
    static void put(Element p,byte[] data){
        add(add(p,X,"xenc:CipherData"),X,"xenc:CipherValue").setTextContent(Base64.getEncoder().encodeToString(data));
    }
    static byte[] get(Element p){
        String value=child(child(p,X,"CipherData"),X,"CipherValue").getTextContent();
        return Base64.getDecoder().decode(value.replaceAll("\\s",""));
    }
    static Cipher oaep(boolean encrypt) throws Exception {
        Cipher c=Cipher.getInstance("RSA/ECB/OAEPPadding");
        c.init(encrypt?Cipher.ENCRYPT_MODE:Cipher.DECRYPT_MODE,key("recipient",!encrypt,encrypt),
            new OAEPParameterSpec("SHA-256","MGF1",MGF1ParameterSpec.SHA256,PSource.PSpecified.DEFAULT));
        return c;
    }
    static void encrypt(Document d,Element target,String scope) throws Exception {
        require(Set.of("Content","Element","Document").contains(scope),"Select Content, Element or Document.");
        require(d.getElementsByTagNameNS(X,"EncryptedData").getLength()==0,"This lab supports only one encrypted region per document.");
        boolean content=scope.equals("Content"), whole=scope.equals("Document");
        var plain=new ByteArrayOutputStream();
        if(content){
            for(Node n=target.getFirstChild();n!=null;n=n.getNextSibling()) plain.write(serialize(n));
        } else plain.write(serialize(whole?d:target));
        // Fresh AES key and 96-bit IV for each operation.
        var generator=KeyGenerator.getInstance("AES"); generator.init(256);
        SecretKey session=generator.generateKey();
        byte[] iv=new byte[12];new SecureRandom().nextBytes(iv);
        Cipher gcm=Cipher.getInstance("AES/GCM/NoPadding");
        gcm.init(Cipher.ENCRYPT_MODE,session,new GCMParameterSpec(128,iv));
        var bytes=new ByteArrayOutputStream();bytes.write(iv);bytes.write(gcm.doFinal(plain.toByteArray()));
        Element data=d.createElementNS(X,"xenc:EncryptedData");
        if(whole) data.setAttribute("MimeType","application/xml");
        else data.setAttribute("Type",X+scope);
        add(data,X,"xenc:EncryptionMethod").setAttribute("Algorithm",AES);
        Element wrapped=add(add(data,DS,"ds:KeyInfo"),X,"xenc:EncryptedKey");
        Element method=add(wrapped,X,"xenc:EncryptionMethod"); method.setAttribute("Algorithm",RSA);
        add(method,DS,"ds:DigestMethod").setAttribute("Algorithm",X+"sha256");
        add(method,X11,"xenc11:MGF").setAttribute("Algorithm",X11+"mgf1sha256");
        put(wrapped,oaep(true).doFinal(session.getEncoded()));
        put(data,bytes.toByteArray());
        if(content){target.setTextContent("");target.appendChild(data);}
        else if(whole){while(d.hasChildNodes()) d.removeChild(d.getFirstChild());d.appendChild(data);}
        else target.getParentNode().replaceChild(data,target);
    }
    static void decrypt(Document d) throws Exception {
        NodeList nodes=d.getElementsByTagNameNS(X,"EncryptedData");
        require(nodes.getLength()==1,"Select a file containing exactly one EncryptedData element.");
        Element data=(Element)nodes.item(0);
        String type=data.getAttribute("Type");
        boolean whole=type.isEmpty() && data==d.getDocumentElement() && "application/xml".equals(data.getAttribute("MimeType"));
        require(whole || type.equals(X+"Element") || type.equals(X+"Content"),"Unknown encryption scope.");
        Element wrapped=child(child(data,DS,"KeyInfo"),X,"EncryptedKey");
        Element method=child(wrapped,X,"EncryptionMethod");
        require(AES.equals(child(data,X,"EncryptionMethod").getAttribute("Algorithm"))
            && RSA.equals(method.getAttribute("Algorithm"))
            && (X+"sha256").equals(child(method,DS,"DigestMethod").getAttribute("Algorithm"))
            && (X11+"mgf1sha256").equals(child(method,X11,"MGF").getAttribute("Algorithm")),"The encryption algorithms do not match the lab settings.");
        byte[] bytes=get(data); require(bytes.length>=28,"Invalid ciphertext length.");
        byte[] plain;
        try{
            var session=new SecretKeySpec(oaep(false).doFinal(get(wrapped)),"AES");
            Cipher gcm=Cipher.getInstance("AES/GCM/NoPadding");
            gcm.init(Cipher.DECRYPT_MODE,session,new GCMParameterSpec(128,bytes,0,12));
            plain=gcm.doFinal(bytes,12,bytes.length-12);
        } catch(GeneralSecurityException e){throw new GeneralSecurityException("Decryption failed. Check the key and ciphertext.");}
        Node parent=data.getParentNode();
        if(whole){
            Document original=parse(plain); d.removeChild(data);
            for(Node n=original.getFirstChild();n!=null;n=n.getNextSibling()) d.appendChild(d.importNode(n,true));
        } else if(type.equals(X+"Element")) parent.replaceChild(d.importNode(parse(plain).getDocumentElement(),true),data);
        else {
            var fragment=new ByteArrayOutputStream();
            fragment.writeBytes("<wrapper>".getBytes(java.nio.charset.StandardCharsets.UTF_8));fragment.writeBytes(plain);
            fragment.writeBytes("</wrapper>".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            Element w=parse(fragment.toByteArray()).getDocumentElement();
            for(Node n=w.getFirstChild();n!=null;n=n.getNextSibling()) parent.insertBefore(d.importNode(n,true),data);
            parent.removeChild(data);
        }
    }
    public static void main(String[] args) throws Exception {launch(true,args);}
}
