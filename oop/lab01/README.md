# ЛР 1. Сортировка массива

Кушниренко Даниил Павлович, группа 5315.

В PowerShell из папки project:

```powershell
mkdir build -Force | Out-Null
$files = (Get-ChildItem src -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -cp "lib/*" -d build $files
java -Dfile.encoding=UTF-8 -cp "build;lib/*" Lab1
```

- [5315_Кушниренко_ЛР1.pdf](report/5315_Кушниренко_ЛР1.pdf)
