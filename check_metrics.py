import zipfile

with zipfile.ZipFile('Campus_Green_Tracker_MCA_Project_Report.docx', 'r') as z:
    doc = z.read('word/document.xml').decode('utf-8')
    print('Explicit page breaks:', doc.count('w:type="page"'))
    print('Total Paragraphs:', doc.count('<w:p>'))
    print('Document XML Length:', len(doc))
    # Count words approximately
    import re
    words = re.findall(r'\b\w+\b', doc)
    print('Word count:', len(words))

