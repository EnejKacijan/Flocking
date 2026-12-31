# Jata rib – Flocking v libGDX

V igri z miško vodiš veliko rdečo ribo. Ko zaplavaš naravnost v jato, se ribe razmaknejo in plavajo mimo tebe. Ko se umakneš, se bližnje ribe spet povežejo v manjše skupine.

![Jata rib pred prihodom velike rdeče ribe](slike/jata.png)

## Zakaj Flocking?

Pri [primeru Flocking v Processingu](https://processing.org/examples/flocking) me je zanimalo, kako lahko z miško vodiš veliko rdečo ribo in kako se ji ostale ribe umikajo, še posebej v jati. 

## Zagon

Projekt uporablja Javo in libGDX 1.14.0. Preizkusil sem ga z JDK 21. V IntelliJ IDEA odpri mapo s `settings.gradle` in zaženi razred `DesktopLauncher`. V PowerShellu lahko igro iz iste mape zaženeš tudi z ukazom `.\gradlew.bat run`. Gradle ob prvem zagonu potrebuje dostop do spleta za prenos manjkajočih knjižnic.

## Upravljanje

| Tipka ali miška | Kaj se zgodi |
| --- | --- |
| Premik miške po vodi | Velika rdeča riba sledi kazalcu. |
| Levi klik v vodi | Dodaš eno ribo. Na začetku jih je 46, največ jih je lahko 120. |
| 1 – Razmik | Riba se umakne sosedam, ki so ji preblizu. |
| 2 – Usklajevanje | Riba prilagodi smer in hitrost povprečni hitrosti sosed. |
| 3 – Povezovanje | Riba zavije proti povprečnemu položaju sosed. |
| Preslednica | Ustaviš ali nadaljuješ simulacijo. |
| R | Ponastaviš jato in vklopiš vsa pravila. |
| H | Odpreš ali zapreš pomoč. |

Pravila preklopiš tudi s klikom na gumbe spodaj. Turkizna pika pomeni, da je pravilo vklopljeno. Za začetek izklopi razmik in počakaj, da jata pride do roba. Ribe se pri obračanju začnejo prekrivati. Nato razmik spet vklopi in z rdečo ribo zaplavaj skozi sredino jate.

![Ribe se umikajo veliki rdeči ribi](slike/umik.png)

## Prenos iz Processinga

V izvirnem primeru Daniela Shiffmana se premikajo trikotniki. V svoji različici sem jih zamenjal z ribami, dodal veliko rdečo ribo kot plenilca in poskrbel, da ribe ob robu zavijejo nazaj v prizor.

V [Fish.java](src/main/java/si/flocking/Fish.java) sem za položaj, hitrost in pospešek uporabil `Vector2`, ki v libGDX opravlja podobno nalogo kot `PVector` v Processingu. Riba upošteva sosede do razdalje 145 enot. Razmik deluje znotraj 54 enot. Ko je plenilec bližje kot 180 enot, se mu riba umakne tudi pri izklopljenih pravilih jate.

V [School.java](src/main/java/si/flocking/School.java) najprej izračunam pospeške vseh rib. Šele v drugi zanki jih premaknem. Tako zadnja riba vidi enake začetne položaje kot prva. V [FlockingGame.java](src/main/java/si/flocking/FlockingGame.java) sem namesto funkcij `setup()` in `draw()` uporabil `create()` in `render()`. Gibanje računam v korakih po 1/60 sekunde, slike pa s `SpriteBatch` obrnem v smer plavanja.

## Kje bi še uporabil isti algoritem?

- Jata ptic, ki ob vzletu obide drevo.
- Skupina nasprotnikov, ki se med zasledovanjem igralca razmakne.
- Spremljevalni droni, ki ohranjajo medsebojno razdaljo.
- Čreda živali, ki beži pred plenilcem.
- Promet pešcev, ki se združujejo pred vhodom.
- Vesoljske ladje, ki po zavoju znova uskladijo smer.

## Kaj bi izboljšal?

Pri obratu ob robu so se ribe sprva močno zgnetle. Ko sem jih začel usmerjati nazaj proti sredini že prej, so imele več prostora za zavoj. Razmik še vedno ne prepreči vseh prekrivanj, posebej ko plenilec stisne jato v kot.

Vsaka riba preveri vse druge. Pri 46 ribah je to 2.070 preverjanj razdalj med ribami na korak, pri 120 pa že 14.280. Za večjo jato bi vodo razdelil na mrežo in za vsako ribo pregledal le bližnje celice.

## Preizkus

Z ukazom `.\gradlew.bat test` zaženeš pet testov za tri pravila jate, odziv na plenilca ter omejitev in ponastavitev števila rib.

## Viri

- Daniel Shiffman, [Flocking – Processing](https://processing.org/examples/flocking)
- Kenney, [Fish Pack 2.0](https://kenney.nl/assets/fish-pack), licenca [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/): slike rib, mehurčkov, peska, kamnov in rastlin. Besedilo licence je v [License.txt](assets/kenney/License.txt).
- Craig Reynolds, [Boids](https://www.red3d.com/cwr/boids/)
- [libGDX – SpriteBatch, TextureRegions, and Sprites](https://libgdx.com/wiki/graphics/2d/spritebatch-textureregions-and-sprites)
