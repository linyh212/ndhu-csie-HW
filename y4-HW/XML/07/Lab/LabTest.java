import java.nio.file.*;
import java.util.*;
import org.w3c.dom.*;
import static java.nio.charset.StandardCharsets.UTF_8;

// Runs with disposable keys, independent of the student's normal key folder.
public class LabTest {
    static int count;
    static void check(boolean ok,String label){
        if(!ok) throw new AssertionError(label);
        System.out.println(++count+"  OK  "+label);
    }
    static Document read(String file)throws Exception{return Lab.parse(Files.readAllBytes(Path.of(file)));}
    static boolean verify(String xml,String scope)throws Exception{
        Document d=Lab.parse(xml.getBytes(UTF_8));
        return XmlSign.verify(d,scope.equals("Document")?d.getDocumentElement():Lab.select(d,"/cardinfo/cardowner/name"),scope);
    }
    public static void main(String[] args)throws Exception{
        Path home=Files.createTempDirectory("xmltest");
        System.setProperty("user.home",home.toString());
        try{
            for(String s:List.of("Content","Element","Document")){
                for(String p:List.of("/addressbook/name/address","/addressbook/name","/addressbook")){
                    Document d=read("addressbook.xml");
                    XmlEncrypt.encrypt(d,s.equals("Document")?d.getDocumentElement():Lab.select(d,p),s);
                    byte[] out=Lab.serialize(d);
                    check(!new String(out,UTF_8).contains("大學路"),"hidden "+s+" "+p);
                    Document copy=Lab.parse(out);
                    XmlEncrypt.decrypt(copy);
                    check(copy.isEqualNode(read("addressbook.xml")),"round trip "+s+" "+p);
                    if(s.equals("Document"))break;
                }
                Document d=read("cardinfo.xml");
                XmlSign.sign(d,s.equals("Document")?d.getDocumentElement():Lab.select(d,"/cardinfo/cardowner/name"),s);
                String xml=new String(Lab.serialize(d),UTF_8);
                check(verify(xml,s),s+" original");
                check(!verify(xml.replace("Kai","KAY"),s),s+" changed name");
                check(verify(xml.replace("lang=\"en\"","lang=\"fr\""),s)==s.equals("Content"),s+" changed lang");
                check(verify(xml.replace("m9818019","m9818020"),s)!=s.equals("Document"),s+" changed sibling");
            }
            Document d=read("transactions.xml");
            try{Lab.select(d,"/transactions/transaction/price");throw new AssertionError();}
            catch(IllegalArgumentException e){check(true,"ambiguous XPath rejected");}
            String path="/transactions/transaction[@Id='T01']";
            XmlSign.sign(d,Lab.select(d,path),"Element");
            XmlEncrypt.encrypt(d,Lab.select(d,path+"/cardno"),"Content");
            d=Lab.parse(Lab.serialize(d));
            check(!XmlSign.verify(d,Lab.select(d,path),"Element"),"ciphertext changes signed subtree");
            Document bad=Lab.parse(Lab.serialize(d));
            Node value=bad.getElementsByTagNameNS(XmlEncrypt.X,"CipherValue").item(1);
            String v=value.getTextContent();
            value.setTextContent((v.startsWith("A")?"B":"A")+v.substring(1));
            try{XmlEncrypt.decrypt(bad);throw new AssertionError();}
            catch(java.security.GeneralSecurityException e){check(true,"tampered ciphertext rejected");}
            XmlEncrypt.decrypt(d);
            check(XmlSign.verify(d,Lab.select(d,path),"Element"),"signature restored after decryption");
            System.out.println("PASS "+count);
        }finally{
            try(var files=Files.walk(home)){
                for(Path p:files.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
            }
        }
    }
}
