import os
import re
import json

directory = r'd:\MobileProject\UI\app\src\main\java\com\example\myapplication\ui'
strings = set()

for root, _, files in os.walk(directory):
    for f in files:
        if f.endswith('.kt'):
            with open(os.path.join(root, f), 'r', encoding='utf-8') as file:
                content = file.read()
                
                matches2 = re.findall(r'(?:text|label|placeholder|title|subtitle|actionText|name|initialName|initialEmail|initialJob|initialPhone)\s*=\s*"([^"\$]+)"', content)
                for m in matches2:
                    if len(m) > 1 and (not m.isascii() or ' ' in m or m.istitle()):
                        strings.add(m)
                        
                matches4 = re.findall(r'CategoryInfo\("[^"]+",\s*"([^"]+)"', content)
                for m in matches4:
                    strings.add(m)
                    
                matches5 = re.findall(r'Text\(\s*"([^"\$]+)"', content)
                for m in matches5:
                    if len(m) > 1:
                        strings.add(m)

with open(r'd:\MobileProject\UI\scratch\strings.json', 'w', encoding='utf-8') as f:
    json.dump(list(strings), f, ensure_ascii=False, indent=2)
print("Done")
