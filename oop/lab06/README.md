# ЛР 6. Чтение и запись XML

Кушниренко Даниил Павлович, группа 5315.

В PowerShell из папки project:

```powershell
mkdir build -Force | Out-Null
$files = (Get-ChildItem src -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -cp "lib/*" -d build $files
java -Dfile.encoding=UTF-8 -cp "build;lib/*" ru.leti.lab6.HotelForm
```

- [5315_Кушниренко_ЛР6.docx](report/5315_Кушниренко_ЛР6.docx)
- [5315_Кушниренко_ЛР6.pdf](report/5315_Кушниренко_ЛР6.pdf)
