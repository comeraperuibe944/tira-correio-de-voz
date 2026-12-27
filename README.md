# Tira Correio

App Android open source para esconder a notificação fixa de "Novo correio de voz" da Vivo, Claro, TIM e outras operadoras sem precisar ligar para a caixa postal e sem root.

Fiz essa versão em português depois de ficar de saco cheio desse ícone grudado na barra de cima do celular Samsung. Você abre o app uma vez, oculta a notificação e fecha. Ele não fica rodando em segundo plano.

## Download

Se você só quer baixar e instalar sem mexer no GitHub, use a página de download:

https://comeraperuibe944.github.io/tira-correio-de-voz/

Ou baixe o arquivo APK direto da última release:

https://github.com/comeraperuibe944/tira-correio-de-voz/releases/latest/download/TiraCorreio-v1.0.0.apk

Funciona em Android 10 ou mais recente (`minSdk 29`), incluindo Samsung Galaxy, Motorola e Xiaomi. O APK sai compilado direto pelo [GitHub Actions](https://github.com/comeraperuibe944/tira-correio-de-voz/actions/workflows/release.yml) com SHA-256 `87c3b842ceec5a924e1f94f8b482e802b7aa2b80632d1cd5ba027d1e64faf5f1`.

## O que o app faz (e o que não faz)

- Código aberto sob licença GPL-3.0, sem anúncios e sem coleta de dados.
- Não tem permissão de internet no `AndroidManifest.xml`, então não envia nada para fora do celular.
- Não precisa de root nem de computador.
- Não fica rodando em segundo plano: o serviço de leitura de notificações para quando você sai do app (`unbindService` + `stopService` no `onStop` e `stopWithTask="true"`).
- Mostra as notificações de correio de voz primeiro, com botão de um toque para ocultar.
- Permite filtrar só as notificações fixas.
- Dá para desfazer a hora que quiser marcando ou desmarcando o item na lista.

## Como instalar

1. Baixe o `TiraCorreio-v1.0.0.apk` pelo link acima e instale no celular (se o Android pedir, autorize instalar apps do navegador).
2. Abra o Tira Correio e toque em "Abrir acesso a notificações" para dar permissão.
3. No Samsung ou em qualquer Android 13 ou superior, se a chave do acesso a notificações aparecer cinza por causa de "configuração restrita":
   - Volte para o app e toque em "Abrir info do app (Android 13+)".
   - Toque nos 3 pontos no canto superior direito da tela.
   - Escolha "Permitir configurações restritas".
   - Volte para a tela de acesso a notificações e ligue o Tira Correio.
4. Na lista principal, toque em "Ocultar correio de voz" ou na notificação que você quer esconder. Depois pode fechar o app.

## Como funciona por baixo dos panos

O Android não deixa cancelar uma notificação marcada como fixa (`ongoing` ou não dispensável). O truque usado aqui é chamar `snoozeNotification(key, 100 anos)` através da API oficial `NotificationListenerService`. O próprio sistema guarda esse adiamento mesmo se você reiniciar o celular.

A notificação só volta se você abrir o app e restaurar ela, ou se o aplicativo de telefone apagar e criar uma notificação nova.

## Como compilar

Precisa de Java 11+ (ou JDK 21) e Android SDK com `compileSdk 34`.

Crie um arquivo `local.properties` na raiz apontando para o seu SDK:

```properties
sdk.dir=/caminho/para/android-sdk
```

E rode:

```bash
./gradlew assembleRelease
```

O APK sem assinatura sai em `app/build/outputs/apk/release/`.

## Créditos e licença

Este projeto é um fork modificado e traduzido de [tjysdsg/notification_remover](https://github.com/tjysdsg/notification_remover), publicado sob a licença GNU GPL v3.0 (veja o arquivo `LICENSE`).

O que mudou nesta versão:

- Interface toda em português do Brasil, focada no caso de uso mais comum aqui (correio de voz da Vivo, Claro e TIM).
- Detecção e destaque de notificações de correio de voz no topo da lista, com botão direto para ocultar.
- Filtro entre todas as notificações e só as fixas.
- Botão para abrir direto a tela de informações do app no Android 13+ (facilita liberar configurações restritas na One UI da Samsung).
- Remoção da permissão `POST_NOTIFICATIONS` que não era usada e da dependência do plugin Kotlin.
- Correção do estado `isConnected` na desconexão do serviço e proteção contra ícone ou título nulos.
- Ícone próprio e página de download em modo claro.
