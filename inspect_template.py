import zipfile
import re

docx_path = r"C:\Users\ashia\.gemini\antigravity\brain\fe068bc1-88c5-41e3-8706-44d415e29f78\.user_uploaded\media_1793800039906_5c197160.docx"
with zipfile.ZipFile(docx_path, 'r') as z:
    doc = z.read('word/document.xml').decode('utf-8')
    drawing = re.search(r'<w:drawing>.*?</w:drawing>', doc)
    if drawing:
        print('Drawing found length:', len(drawing.group(0)))
        with open('drawing_snippet.xml', 'w', encoding='utf-8') as f:
            f.write(drawing.group(0))
        print('Wrote drawing_snippet.xml')
    styles = z.read('word/styles.xml').decode('utf-8')
    style_ids = re.findall(r'w:styleId="([^"]+)"', styles)
    print('Available style IDs:', sorted(list(set(style_ids))))
    
    # Check cover page XML structure up to Table of Contents
    toc_idx = doc.find('Table of Contents')
    if toc_idx != -1:
        print('TOC index:', toc_idx)
        with open('cover_page_snippet.xml', 'w', encoding='utf-8') as f:
            f.write(doc[:toc_idx])
        print('Wrote cover_page_snippet.xml')

