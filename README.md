# AURUM SCAN 0.1.0

## Xaaladda (si daacad ah)

- **Lama dhisin oo lama tijaabin taleefan.** Koodhka Android weli ma compile-garoobin.
- Waxa keliya ee la tijaabiyey: xisaabta calaamadda, akhrinta xogta, codka (volume/xawaare) iyo CSV.

## Sidee APK loo helaa

### A. GitHub (kombiyuutar xoog leh looma baahna)
1. Samee akoon github.com iyo repository cusub.
2. Geli dhammaan faylasha gudaha folder-ka `AurumScan`, oo ay ku jirto `.github`.
3. Fur **Actions** > **Build APK** > sug inta ay cagaar noqonayso.
4. Ka soo deji **AurumScan-debug-apk** qaybta Artifacts.

Haddii ay guul-darraysato, koobi qoraalka khaladka oo ii soo dir.

### B. Android Studio
Open > dooro folder-ka `AurumScan` > sug Gradle sync > Run.

APK-gani waa **debug**. Release APK wuxuu u baahan yahay furahaaga saxiixa:
Build > Generate Signed App Bundle / APK.

## Qaabka xogta qalabka
Hal saf akhriskiiba, Bluetooth Classic (SPP) ama Wi-Fi TCP:

    signal[,qoto_m[,F|B|L|R[,kalsooni 0-100]]]

Tani ma aha borotokool shirkad. Waxay ku habboon tahay qalab aad adigu barnaamij gareyn
karto (tusaale Arduino/ESP32). Qalab ganacsi wuxuu u baahan yahay `SensorAdapter` cusub.

## Weli maqan
BLE, USB, Google Maps gudaha app-ka (hadda wuxuu furaa app khariidadeed), akoonno
isticmaale, ogeysiisyo, shaqo gadaal (background), cutubyo cabbir (mitir keliya),
codad gaar ah oo la habeyn karo, sawirrada mineral-ka, sawirka oo PDF-ka lagu daro,
soo celinta xogta (restore), integration tests.

## Digniin
Calaamad ma aha caddayn dahab. Ku xaqiiji muunad iyo shaybaar. Ka hor inta aadan qodin,
hubi oggolaanshaha dhulka, khatarta miinooyinka iyo waxyaabaha qarxa ee dhulka hoostiisa.
