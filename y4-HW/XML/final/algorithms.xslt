<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method="html" encoding="UTF-8"/>
  <xsl:param name="ext" select="'.xml'"/>
  <xsl:template match="/">
    <html lang="zh-Hant">
      <head>
        <title><xsl:value-of select="algorithms/title"/></title>
        <meta name="viewport" content="width=device-width, initial-scale=1"/>
        <link rel="stylesheet" href="style.css"/>
      </head>
      <body>
        <p class="label">CS LEARNING HUB  /  ALGORITHMS</p>
        <h1><xsl:value-of select="algorithms/title"/></h1>
        <table>
          <tr><th>類別</th><th>演算法名稱</th><th>時間複雜度</th><th>核心概念</th></tr>
          <xsl:for-each select="algorithms/algo">
            <tr>
              <td><xsl:value-of select="@category"/></td>
              <td><strong><xsl:value-of select="name"/></strong></td>
              <td><code><xsl:value-of select="time"/></code></td>
              <td><xsl:value-of select="note"/></td>
            </tr>
          </xsl:for-each>
        </table>
        <a href="index{$ext}">← 返回 CS Learning Hub</a>
      </body>
    </html>
  </xsl:template>
</xsl:stylesheet>