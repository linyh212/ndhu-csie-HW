<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method="html" encoding="UTF-8"/>
  <xsl:param name="ext" select="'.xml'"/>
  <xsl:template match="/">
    <html lang="zh-Hant">
      <head>
        <title><xsl:value-of select="resources/title"/></title>
        <meta name="viewport" content="width=device-width, initial-scale=1"/>
        <link rel="stylesheet" href="style.css"/>
      </head>
      <body>
        <p class="label">CS LEARNING HUB  /  RESOURCES</p>
        <h1><xsl:value-of select="resources/title"/></h1>
        <dl>
          <xsl:for-each select="resources/item">
            <dt><xsl:value-of select="name"/></dt>
            <dd><xsl:value-of select="desc"/></dd>
          </xsl:for-each>
        </dl>
        <a href="index{$ext}">← 返回 CS Learning Hub</a>
      </body>
    </html>
  </xsl:template>
</xsl:stylesheet>