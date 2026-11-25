# ЛР 9. Модульные тесты JUnit

Кушниренко Даниил Павлович, группа 5315.

В PowerShell из папки project:

```powershell
mkdir build -Force | Out-Null
$files = (Get-ChildItem src -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -cp "lib/*" -d build $files
java -Dfile.encoding=UTF-8 -cp "build;lib/*" ru.leti.lab9.HotelForm
java -cp "build;lib/*" org.junit.runner.JUnitCore ru.leti.lab9.test.AllTests
```

- [5315_Кушниренко_ЛР9.docx](report/5315_Кушниренко_ЛР9.docx)
- [5315_Кушниренко_ЛР9.pdf](report/5315_Кушниренко_ЛР9.pdf)
