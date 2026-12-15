<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <xsl:template match="/">
        <html>
            <head>
                <meta charset="UTF-8"/>
                <title>課程書單目錄 (Course Catalog)</title>
                <style>
                    body { font-family: Arial, "Microsoft JhengHei", sans-serif; margin: 20px; }
                    table { border-collapse: collapse; width: 100%; }
                    th, td { border: 1px solid #333; padding: 8px 12px; text-align: left; }
                    th { background-color: #2b5b84; color: white; }
                </style>
            </head>
            <body>
                <h2>NDHU 課程參考書單</h2>
                <table>
                    <tr>
                        <th>書籍編號</th>
                        <th>書名</th>
                        <th>作者</th>
                        <th>系所單位</th>
                        <th>價格 (NTD)</th>
                    </tr>
                    <xsl:for-each select="catalog/book">
                        <tr>
                            <td><xsl:value-of select="@id"/></td>
                            <td><xsl:value-of select="title"/></td>
                            <td><xsl:value-of select="author"/></td>
                            <td><xsl:value-of select="department"/></td>
                            <td><xsl:value-of select="price"/></td>
                        </tr>
                    </xsl:for-each>
                </table>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>