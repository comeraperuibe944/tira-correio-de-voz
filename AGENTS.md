# AGENTS.md

Guia curto para quem for contribuir ou mexer neste repositório (incluindo agentes de IA).

## Estrutura

- `app/src/main/java/br/com/comeraperuibe944/tiracorreio/`: código Java do app (sem Kotlin).
- `app/src/main/res/`: layouts Material 3, strings em português do Brasil, cores e ícone vetorial adaptativo.
- `docs/`: site estático servido pelo GitHub Pages em modo claro (`index.html`, `robots.txt`, `sitemap.xml`, `llms.txt`, `.nojekyll`).
- `LICENSE`: GPL-3.0, herdada do projeto base `tjysdsg/notification_remover`.

## Regras importantes do app

- Mantenha o app sem permissão de `INTERNET` no `AndroidManifest.xml`.
- Mantenha `android:stopWithTask="true"` no `NotificationListener` e o `unbindService` + `stopService` no `onStop()` de `NotificationListenerActivity`. O app não roda em segundo plano.
- Ao adicionar novas melhorias, mantenha os créditos para `tjysdsg/notification_remover` sob GPL-3.0.
- Nunca versione `local.properties`, `*.jks`, `*.keystore`, `*.apk` ou `dist/`.

## Como compilar

```bash
./gradlew assembleRelease --no-daemon
```

Se o Maven Central (`repo.maven.apache.org`) devolver HTTP 429, use um init script redirecionando para `https://maven-central.storage-download.googleapis.com/maven2/`.

Para assinar uma release local, use `zipalign -f -p 4` e `apksigner sign` com v1, v2 e v3 habilitados. Depois verifique com `apksigner verify --verbose` e `aapt2 dump badging`.

## Publicação de release e Pages

- Suba a tag e o APK com `gh release create vX.Y.Z TiraCorreio-vX.Y.Z.apk`.
- Se mudar a versão, atualize o link da release e os textos de versão em `README.md`, `docs/index.html` e `docs/llms.txt`.
- O GitHub Pages publica direto da pasta `/docs` na branch `main`.

## Tom de escrita

- Escreva em português brasileiro direto e simples, como alguém explicando para um amigo ou colega.
- Evite adjetivos exagerados de marketing, travessões, emojis decorativos em lista e títulos com todas as iniciais maiúsculas.
- Mantenha a página `docs/index.html` em modo claro e leve, sem frameworks externos de JavaScript.
