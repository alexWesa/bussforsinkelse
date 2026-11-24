## Bussforsinkelse

Om du har stått på et busstopp og ventet og ventet uten at tiden på tabellen går ned. Eller du kommer tidsnok, men bussen er allerede kjørt fra stoppet 
da har vi vært i samme båt. Det fikk meg til å tenke, hvor ofte er det avvik i avgangstiden til en buss. 

## Data
Jeg har foreløpig samlet inn data i over en uke for mine lokale stopp (ca. 10 000 unike avganger som data, fordelt på fire stopp), og det som foreløpig blir vist er interessant.
Avvik er her målt ved forskjellen mellom når rutetabellen sier bussen skal være på stoppet, og når sanntidsdataen faktisk sier den er der. 
Dataen hentes ved et Java-program som kaller Entur sin API hvert 30. sekund og lagrer dette i en PostgreSQL-database. Jeg kjører innsamleren på en virtuell maskin så den kan kjøre uavbrutt.

## Foreløpige funn

Rundt 40% av bussene som kommer fra sentrum og til Gyldenpris er mere enn *tre minutter* forsinket!
Motsatt vei (mot sentrum) er det rundt 10-15%. Men bussene som kjører gjennom Løvstakktunnelen (mot sentrum) er 15% av tiden mer enn 30 sekund før tiden ved stoppet!

En mulig forklaring for at det er flere forsinkelser fra sentrum er at det er mere trafikk som kan hopes opp der (har ikke undersøkt nærmere). 



Jeg holder på med en frontend for å presentere dataen.

*Dataen er hentet fra sanntidsdata fra Entur.* 

