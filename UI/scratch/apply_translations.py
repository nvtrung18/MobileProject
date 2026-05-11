import os
import re
import json

path = r'd:\MobileProject\UI\scratch\translations.json'
with open(path, 'r', encoding='utf-8') as f:
    translations = json.load(f)

directory = r'd:\MobileProject\UI\app\src\main\java\com\example\myapplication\ui'
modified_files = []

for root, _, files in os.walk(directory):
    for f in files:
        if f.endswith('.kt'):
            file_path = os.path.join(root, f)
            with open(file_path, 'r', encoding='utf-8') as file:
                content = file.read()
            
            original_content = content
            
            # 1. Text("...")
            def replacer1(m):
                s = m.group(1)
                if s in translations and f'"{s}".tr' not in m.group(0):
                    return f'Text("{s}".tr'
                return m.group(0)
            content = re.sub(r'Text\(\s*"([^"\$]+)"', replacer1, content)
            
            # 2. param = "..."
            def replacer2(m):
                param = m.group(1)
                s = m.group(2)
                if s in translations and f'"{s}".tr' not in m.group(0):
                    return f'{param} = "{s}".tr'
                return m.group(0)
            content = re.sub(r'(text|label|placeholder|title|subtitle|actionText|name|initialName|initialEmail|initialJob|initialPhone)\s*=\s*"([^"\$]+)"', replacer2, content)
            
            # 3. defaultCategories CategoryInfo("1", "Ăn uống"...)
            def replacer3(m):
                s = m.group(1)
                if s in translations and f'"{s}".tr' not in m.group(0):
                    return f'CategoryInfo("{m.group(2)}", "{s}".tr'
                return m.group(0)
            content = re.sub(r'CategoryInfo\("([^"]+)",\s*"([^"]+)"', replacer3, content)
            
            if content != original_content:
                with open(file_path, 'w', encoding='utf-8') as file:
                    file.write(content)
                modified_files.append(file_path)

print(f"Modified {len(modified_files)} files")

# Now inject EnTranslations and .tr to AppData.kt
appdata_path = r'd:\MobileProject\UI\app\src\main\java\com\example\myapplication\ui\components\AppData.kt'
with open(appdata_path, 'r', encoding='utf-8') as f:
    appdata = f.read()

if "currentAppLanguage" not in appdata:
    appdata = appdata.replace("import androidx.compose.runtime.compositionLocalOf", "import androidx.compose.runtime.compositionLocalOf\nimport androidx.compose.runtime.getValue\nimport androidx.compose.runtime.setValue\nimport androidx.compose.runtime.mutableStateOf")
    
    inject_code = """
var currentAppLanguage by mutableStateOf("vi")

val EnTranslations = mapOf(
"""
    for k, v in translations.items():
        inject_code += f'    "{k}" to "{v}",\n'
    
    inject_code += """)

val String.tr: String
    get() {
        if (currentAppLanguage == "vi" || currentAppLanguage == "Tiếng Việt") return this
        return EnTranslations[this] ?: this
    }
"""
    appdata = appdata + "\n" + inject_code
    
    # Change val defaultCategories to getter
    appdata = appdata.replace("val defaultCategories = listOf(", "val defaultCategories: List<CategoryInfo>\n    get() = listOf(")
    appdata = appdata.replace("val savingPresets = listOf(", "val savingPresets: List<SavingPreset>\n    get() = listOf(")
    
    with open(appdata_path, 'w', encoding='utf-8') as f:
        f.write(appdata)
    print("Updated AppData.kt")
