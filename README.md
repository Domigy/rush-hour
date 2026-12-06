# Rush Hour NxM

Kétszemélyes parancssoros Rush Hour játék Java 21-ben (Maven, H2 adatbázis, JUnit 5 + Mockito, JaCoCo, Checkstyle).

## Játékmenet röviden
- Alapértelmezett pálya: 6×12 (`a..l` oszlopok, `1..6` sorok).
- Humán játékos céljárműve: `A` (kijárat: `l3 JOBBRA`), AI céljárműve: `B` (kijárat: `a4 BALRA`).
- A játékosok felváltva bármelyik járművet elcsúsztathatják a saját tengelye mentén. Az nyer, aki hamarabb kivezeti a saját céljárművét a kijáratán.

## Parancsok
- `lep <id> <fel|le|balra|jobbra> <lépés>` vagy `lep <id> ki`
- `lepesek [id]` — lehetséges lépések listázása
- `mutat` — tábla kirajzolása
- `mentes <fájl.(txt|json|xml)>` — állás mentése
- `betoltes <fájl.(txt|json|xml)>` — pálya/állás betöltése
- `uj` / `uj ures <sor> <oszlop>` — új játék
- `ranglista` — H2 high score táblázat
- `sugo` / `kilepes`

## Build és futtatás

```bash
mvn clean install
java -jar target/rush-hour-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Opcionálisan indító fájl is megadható:

```bash
java -jar target/rush-hour-1.0-SNAPSHOT-jar-with-dependencies.jar samples/sample-board.txt
```
