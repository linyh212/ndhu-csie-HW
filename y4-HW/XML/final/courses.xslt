<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method="html" encoding="UTF-8"/>
  <xsl:param name="ext" select="'.xml'"/>
  <xsl:template match="/">
    <html lang="zh-Hant">
      <head>
        <title><xsl:value-of select="courses/title"/></title>
        <meta name="viewport" content="width=device-width, initial-scale=1"/>
        <link rel="stylesheet" href="style.css"/>
      </head>
      <body>
        <p class="label">CS LEARNING HUB  /  COURSES</p>
        <h1><xsl:value-of select="courses/title"/></h1>
        <table>
          <tr><th>年級</th><th>課程名稱</th><th>領域</th><th>學分</th><th>核心內容</th></tr>
          <xsl:for-each select="courses/course">
            <tr>
              <td><xsl:value-of select="@year"/></td>
              <td><strong><xsl:value-of select="name"/></strong></td>
              <td><xsl:value-of select="field"/></td>
              <td><xsl:value-of select="@credits"/></td>
              <td><xsl:value-of select="desc"/></td>
            </tr>
          </xsl:for-each>
        </table>
        <a href="index{$ext}">← 返回 CS Learning Hub</a>
      </body>
    </html>
  </xsl:template>
</xsl:stylesheet>