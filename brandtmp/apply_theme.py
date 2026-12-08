import pathlib
import re

TARGET = pathlib.Path('app/src/main/java/com/cowlsly/ensouled/ui/MainActivity.kt')
IMPORT = 'import com.cowlsly.ensouled.ui.theme.cowlslyColorScheme'
PATTERN = r'if\s*\(\s*isSystemInDarkTheme\(\)\s*\)\s*darkColorScheme\(\)\s*else\s*lightColorScheme\(\)'

if not TARGET.exists():
    print('MainActivity.kt not found; nothing to do')
else:
    text = TARGET.read_text(encoding='utf-8')
    updated = re.sub(PATTERN, 'cowlslyColorScheme(isSystemInDarkTheme())', text)
    if updated == text:
        print('no stock Material theme call found; left unchanged')
    else:
        if IMPORT not in updated:
            lines = updated.split('\n')
            index = max(i for i, line in enumerate(lines) if line.startswith('import '))
            lines.insert(index + 1, IMPORT)
            updated = '\n'.join(lines)
        TARGET.write_text(updated, encoding='utf-8')
        print('patched MainActivity.kt to use cowlslyColorScheme')
