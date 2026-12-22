<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method="html" encoding="UTF-8"/>
  <xsl:param name="ext" select="'.xml'"/>
  <xsl:template match="/">
    <html lang="zh-Hant">
      <head>
        <title><xsl:value-of select="hub/title"/></title>
        <meta name="viewport" content="width=device-width, initial-scale=1"/>
        <link rel="stylesheet" href="style.css"/>
      </head>
      <body>
        <p class="label">COMPUTER SCIENCE  /  FINAL PROJECT</p>
        <h1><xsl:value-of select="hub/title"/></h1>
        <p class="subtitle"><xsl:value-of select="hub/subtitle"/></p>
        <ul>
          <xsl:for-each select="hub/page">
            <li><a href="{@file}{$ext}"><xsl:value-of select="."/></a></li>
          </xsl:for-each>
        </ul>
      </body>
    </html>
  </xsl:template>
</xsl:stylesheet>