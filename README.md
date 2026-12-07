# Bioskop Lumen

Java Swing aplikacija za rezervaciju bioskopskih karata. Administrator bira projekciju, označava sedišta i izdaje standardne ili studentske karte. Lokalna SQLite baza pamti podatke između pokretanja.

## Pokretanje u Eclipse IDE

1. Koristite JDK 17 ili noviji i Eclipse IDE for Java Developers.
2. U Eclipse-u izaberite File → Import → General → Existing Projects into Workspace.
3. Izaberite Select archive file, pronađite ZIP, označite projekat Bioskop i kliknite Finish. Ako u radnom prostoru već imate projekat Bioskop, otvorite novi prostor preko File → Switch Workspace → Other.
4. Otvorite src → bioskop → Aplikacija.java i izaberite Run As → Java Application.
5. Za korisničko ime unesite **1**, a za lozinku **1**.

## Rad u aplikaciji

- **Rezerviši mesta** — označite sedišta, unesite kupca i vrstu karte, pa kliknite Rezerviši. Studentski popust je 20%.
- **Rezervacije** — označite kartu u tabeli. Možete promeniti kupca, vrstu karte i sedište za istu projekciju ili otkazati kartu. Otkazano mesto odmah je slobodno.
- **Administracija** — kliknite Izmeni projekciju za promenu filma, žanra, vremena ili cene. Promena osnovne cene važi za buduće kupovine. Promena vrste već izdate karte primenjuje tarifu na osnovicu koja je važila pri kupovini.
- **Odjavi se** — vraća na početni ekran.

## Lokalna baza

Prva uspešna prijava kreira fajl bioskop.db u folderu BioskopLumen unutar korisničkog foldera. U Windows File Explorer-u unesite %USERPROFILE%\BioskopLumen u adresnu traku. Tabele projekcije i karte inicijalizuju se automatski. Na novoj bazi pojavljuju se tri početne projekcije. Svi projekti pokrenuti pod istim korisnikom na istom računaru koriste taj fajl.

SQLite JDBC i SLF4J biblioteke nalaze se u folderu lib i već su povezane kroz .classpath. Za ovaj projekat koristite ceo ZIP, uključujući lib i Eclipse podešavanja.

U Administraciji možete dodati novi termin ili označiti projekciju i obrisati je. Brisanje je dostupno samo za projekciju bez rezervacija. Na rasporedu kliknite oznaku sedišta (npr. A1) za izbor ili ponovo kliknite za poništavanje izbora. Brojači ispod sale prikazuju stanje za izabranu projekciju. Mesto je zauzeto tek nakon potvrđene rezervacije.
