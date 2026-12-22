資工系學習與資源指南｜CS Learning Hub

解壓縮後，從 CSLearningHub 資料夾中的 index.xml 開始。本專案包含 5 份
XML 文件（1 份首頁與 4 份內容頁），請搭配同名的 XSLT 將各份 XML 分別
轉成 HTML。首頁的四個連結預設指向 courses.xml、languages.xml、
algorithms.xml 與 resources.xml。

若要產生可離線瀏覽的 HTML，可使用隨附的 Preview.java。編譯並執行後，
工具會將 ext 參數設為 .html，並在同一資料夾建立或覆寫同名 HTML 檔案。
指令如下：
  javac Preview.java
  java Preview

產生完成後，請開啟 index.html，測試四個導覽連結及各頁的返回首頁連結。
本專案符合期末作業至少 5 份 XML 的要求，且所有檔案皆使用相對路徑。
專案資料均為學習整理範例。

---

Extract the ZIP and start with index.xml in CSLearningHub. This project
contains 5 XML files (1 home page and 4 content pages). Transform each XML
file with its matching XSLT stylesheet. The home page links to courses.xml,
languages.xml, algorithms.xml, and resources.xml by default.

For offline HTML browsing, you can use Preview.java in CSLearningHub.
It sets the ext parameter to .html and creates or overwrites matching
HTML files in the same folder. Run:
  javac Preview.java
  java Preview

After transforming, open index.html to test all four links and the return
home link on each page. This project meets the requirement of at least
5 XML files, and all paths are relative. All data is for study reference.