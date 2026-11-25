# ЛР 3. Обработка событий

Кушниренко Даниил Павлович, группа 5315.

В PowerShell из папки project:

```powershell
mkdir build -Force | Out-Null
$files = (Get-ChildItem src -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -cp "lib/*" -d build $files
java -Dfile.encoding=UTF-8 -cp "build;lib/*" ru.leti.lab3.HotelForm
```

- [5315_Кушниренко_ЛР3.docx](report/5315_Кушниренко_ЛР3.docx)
- [5315_Кушниренко_ЛР3.pdf](report/5315_Кушниренко_ЛР3.pdf)
