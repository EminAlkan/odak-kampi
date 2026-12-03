# Odak Kampı

YKS ve KPSS öğrencileri için odak sayacı, çalışma takibi ve deneme net takibi.

## Derleme

Her `main` güncellemesinde GitHub Actions uygulamayı derler ve **Releases** bölümüne iki dosya koyar:

- `odak-kampi-test-N.apk`: Telefona doğrudan kurup denemek için.
- `odak-kampi-N.aab`: Google Play Console'a yüklemek için.

## Gerekli GitHub Secrets (Settings → Secrets and variables → Actions)

| Ad | Açıklama |
| --- | --- |
| `KEYSTORE_BASE64` | Yükleme anahtarı (.jks) base64 hali |
| `KEYSTORE_PASSWORD` | Anahtar deposu şifresi |
| `KEY_ALIAS` | Anahtar adı |
| `KEY_PASSWORD` | Anahtar şifresi |
| `ADMOB_APP_ID` | AdMob uygulama kimliği (`ca-app-pub-...~...`) |
| `ADMOB_BANNER_ID` | Banner reklam birimi |
| `ADMOB_INTERSTITIAL_ID` | Geçiş reklam birimi |
| `ADMOB_REWARDED_ID` | Ödüllü reklam birimi |

AdMob kimlikleri girilmezse Google'ın test reklamları gösterilir (gelir getirmez).
