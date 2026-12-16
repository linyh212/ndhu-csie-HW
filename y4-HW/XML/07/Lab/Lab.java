import java.awt.*;
import javax.swing.*;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.security.spec.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.*;
import org.w3c.dom.*;

// Common XML, key storage and Swing front end. For local classroom data only.
class Lab {
    static final String DS="http://www.w3.org/2000/09/xmldsig#";
    static final Path KEYS=Path.of(System.getProperty("user.home"),".xml-security-lab");
    static void require(boolean condition,String error) {
        if(!condition) throw new IllegalArgumentException(error);
    }
    static Document parse(byte[] xml) throws Exception {
        var f=DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING,true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
        f.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD,"");
        f.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA,"");
        return f.newDocumentBuilder().parse(new ByteArrayInputStream(xml));
    }
    static byte[] serialize(Node n) throws Exception {
        Transformer t=TransformerFactory.newInstance().newTransformer();
        t.setOutputProperty(OutputKeys.METHOD,"xml");
        t.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION,"yes");
        t.setOutputProperty(OutputKeys.INDENT,"no");
        var b=new ByteArrayOutputStream();
        t.transform(new DOMSource(n),new StreamResult(b));
        return b.toByteArray();
    }
    static Element select(Document d,String path) throws Exception {
        var factory=XPathFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING,true);
        NodeList list=(NodeList)factory.newXPath().evaluate(path,d,XPathConstants.NODESET);
        require(list.getLength()==1 && list.item(0) instanceof Element,
            "Select exactly one element. Matching nodes: "+list.getLength()+". Check the XPath or add [1] to narrow the selection.");
        return (Element)list.item(0);
    }
    static synchronized Key key(String role,boolean secret,boolean create) throws Exception {
        Path pub=KEYS.resolve(role+".pub"), prv=KEYS.resolve(role+".pk8");
        if(create && !Files.exists(pub) && !Files.exists(prv)){
            Files.createDirectories(KEYS);
            var generator=KeyPairGenerator.getInstance("RSA");
            generator.initialize(3072);
            var pair=generator.generateKeyPair();
            Files.write(prv,pair.getPrivate().getEncoded(),StandardOpenOption.CREATE_NEW);
            Files.write(pub,pair.getPublic().getEncoded(),StandardOpenOption.CREATE_NEW);
        }
        var k=KeyFactory.getInstance("RSA");
        if(secret) return k.generatePrivate(new PKCS8EncodedKeySpec(Files.readAllBytes(prv)));
        return k.generatePublic(new X509EncodedKeySpec(Files.readAllBytes(pub)));
    }
    static String run(boolean enc,boolean reverse,Path input,String path,String scope) throws Exception {
        require(Files.isRegularFile(input) && Files.size(input)<=2_000_000,"Select an XML file no larger than 2 MB.");
        Document d=parse(Files.readAllBytes(input));
        if(enc && reverse) XmlEncrypt.decrypt(d);
        else {
            Element target=scope.equals("Document")?d.getDocumentElement():select(d,path);
            if(enc) XmlEncrypt.encrypt(d,target,scope);
            else if(reverse){
                boolean ok=XmlSign.verify(d,target,scope);
                return (ok?"PASS  Signature verified.":"FAIL  Signature verification failed.")+"  |  "+scope+"  "+(scope.equals("Document")?"/":path);
            } else XmlSign.sign(d,target,scope);
        }
        byte[] out=serialize(d);
        String suffix=enc?(reverse?"decrypted":"encrypted-"+scope):"signed-"+scope;
        String base=input.getFileName().toString().replaceFirst("(?i)\\.xml$","");
        Path file=input.resolveSibling(base+"-"+suffix+".xml");
        for(int i=2;Files.exists(file);i++) file=input.resolveSibling(base+"-"+suffix+"-"+i+".xml");
        Files.write(file,out,StandardOpenOption.CREATE_NEW);
        return "Saved to "+file.toAbsolutePath();
    }
    static void launch(boolean enc,String[] args) throws Exception {
        java.util.Locale.setDefault(java.util.Locale.ENGLISH);
        JComponent.setDefaultLocale(java.util.Locale.ENGLISH);
        UIManager.getDefaults().setDefaultLocale(java.util.Locale.ENGLISH);
        if(args.length>0){
            require(args.length==4 && (args[0].equals(enc?"encrypt":"sign") || args[0].equals(enc?"decrypt":"verify")),
                    "action input.xml XPath Element|Content|Document");
            System.out.println(run(enc,args[0].equals(enc?"decrypt":"verify"),Path.of(args[1]),args[2],args[3]));
            return;
        }
        SwingUtilities.invokeLater(()->window(enc));
    }
    static String errorMessage(Throwable cause){
        if(cause instanceof IllegalArgumentException && !(cause instanceof InvalidPathException))
            return cause.getMessage();
        if(cause instanceof InvalidPathException) return "Invalid file path. Use Browse to select an XML file.";
        if(cause instanceof XPathExpressionException) return "Invalid XPath. Check the expression and try again.";
        if(cause instanceof org.xml.sax.SAXException) return "Cannot parse the XML. Check the syntax and remove any DOCTYPE declaration.";
        if(cause instanceof NoSuchFileException) return "File or key missing. Check the input file and lab key folder.";
        if(cause instanceof IOException) return "Cannot read or write a file. Check the path and access permissions.";
        if(cause instanceof GeneralSecurityException) return "Cryptographic operation failed. Check the keys and input data.";
        return "Operation failed. Check the selected file, XPath and scope.";
    }
    static void window(boolean enc){
        JFrame f=new JFrame(enc?"XML Encryption  |  Encrypt and Decrypt":"XML Signature  |  Sign and Verify");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setContentPane(panel(enc));f.pack();f.setLocationRelativeTo(null);f.setVisible(true);
    }
    static JPanel panel(boolean enc){
        var body=new JPanel(new BorderLayout(8,12));
        body.setBorder(BorderFactory.createEmptyBorder(16,18,16,18));
        var rows=new JPanel(new GridLayout(0,1,4,6));
        var input=new JTextField(enc?"addressbook.xml":"cardinfo.xml");
        var path=new JTextField(enc?"/addressbook/name/address":"/cardinfo/cardowner/name");
        var browse=new JButton("Browse...");
        var fileRow=new JPanel(new BorderLayout(8,0));
        fileRow.add(input); fileRow.add(browse,BorderLayout.EAST);
        browse.addActionListener(e->{
            var chooser=new JFileChooser();
            chooser.setDialogTitle("Open XML File");
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("XML files (*.xml)", "xml"));
            java.io.File folder=new java.io.File(input.getText()).getAbsoluteFile().getParentFile();
            if(folder!=null && folder.isDirectory()) chooser.setCurrentDirectory(folder);
            if(chooser.showOpenDialog(body)==JFileChooser.APPROVE_OPTION) input.setText(chooser.getSelectedFile().toString());
        });
        var scope=new JComboBox<>(enc?new String[]{"Content","Element","Document"}:new String[]{"Element","Content","Document"});
        scope.addActionListener(e->path.setEnabled(!"Document".equals(scope.getSelectedItem())));
        rows.add(new JLabel("01   XML file")); rows.add(fileRow);
        rows.add(new JLabel("02   Tag Path   /   XPath")); rows.add(path);
        rows.add(new JLabel("03   Scope")); rows.add(scope);
        var actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
        var go=new JButton(enc?"Encrypt":"Sign");
        var back=new JButton(enc?"Decrypt":"Verify");
        actions.add(go);actions.add(back);
        actions.add(new JLabel(enc?"Decrypt locates the single EncryptedData element automatically.":"To verify, use the same path and scope you used to sign."));
        rows.add(actions);
        var log=new JTextArea(7,56); log.setEditable(false);log.setLineWrap(true);
        log.setText("Output files are saved in the same folder as the input file.\nLab key folder: "+KEYS+"\n");
        for(JButton b:new JButton[]{go,back}) b.addActionListener(e->{
            String file=input.getText().trim(), xp=path.getText().trim(), mode=(String)scope.getSelectedItem();
            go.setEnabled(false);back.setEnabled(false);
            new SwingWorker<String,Void>(){
                protected String doInBackground() throws Exception {return Lab.run(enc,b==back,Path.of(file),xp,mode);}
                protected void done(){
                    try {log.append(get()+"\n");}
                    catch(Exception ex){log.append("Error: "+errorMessage(ex.getCause())+"\n");}
                    go.setEnabled(true); back.setEnabled(true); log.setCaretPosition(log.getDocument().getLength());
                }
            }.execute();
        });
        body.add(rows,BorderLayout.NORTH);body.add(new JScrollPane(log));
        return body;
    }
}
