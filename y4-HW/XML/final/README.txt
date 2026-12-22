校園活動指南｜Campus Guide

解壓縮後，從 CampusGuide 資料夾中的 index.xml 開始。請搭配同名的 XSLT
將三份 XML 分別轉成 HTML。首頁的兩個連結預設指向 events.xml 與 clubs.xml。
若要產生可離線瀏覽的 HTML，可使用隨附的 Preview.java。
工具會將 ext 設為 .html，並在同一資料夾建立或覆寫同名 HTML。開啟
index.html，測試兩個連結及各頁的返回首頁連結。

本範例只有 3 份 XML。期末作業至少需要 5 份，含首頁。新增頁面時，請將
同名的 XML 和 XSLT 放在主資料夾，並在 index.xml 的 guide 內加入
<page file="places">Campus places</page> 之類的項目。file 不含副檔名。
範例資料均為虛構。

Extract the ZIP and start with index.xml in CampusGuide. Transform each XML file
with its matching XSLT stylesheet. The home page links to events.xml and clubs.xml
by default. For offline HTML, you can use Preview.java in CampusGuide. It sets ext to .html and creates or overwrites matching HTML files in
the same folder. Open index.html, follow both links and return home from each page.

This example has 3 XML files. The project requires at least 5, including the home page.
For a new page, put a matching XML and XSLT pair in the main folder. Add an entry
such as <page file="places">Campus places</page> inside guide in index.xml.
Omit the extension in file. All sample data is fictional.
