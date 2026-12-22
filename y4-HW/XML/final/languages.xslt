<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method="html" encoding="UTF-8"/>
  <xsl:param name="ext" select="'.xml'"/>
  <xsl:template match="/">
    <html lang="zh-Hant">
      <head>
        <title><xsl:value-of select="languages/title"/></title>
        <meta name="viewport" content="width=device-width, initial-scale=1"/>
        <link rel="stylesheet" href="style.css"/>
      </head>
      <body>
        <p class="label">CS LEARNING HUB  /  LANGUAGES</p>
        <h1><xsl:value-of select="languages/title"/></h1>
        <table>
          <tr><th>語言</th><th>執行方式</th><th>主要應用</th><th>代表工具 / 框架</th></tr>
          <xsl:for-each select="languages/lang">
            <tr>
              <td><strong><xsl:value-of select="name"/></strong></td>
              <td><xsl:value-of select="@type"/></td>
              <td><xsl:value-of select="use"/></td>
              <td><xsl:value-of select="framework"/></td>
            </tr>
          </xsl:for-each>
        </table>
        <a href="index{$ext}">← 返回 CS Learning Hub</a>
      </body>
    </html>
  </xsl:template>
</xsl:stylesheet>