# Walkthrough - Substituição de Logo e Limpeza da Tela de Login

Atualizamos a tela de login do aplicativo Pokemax incorporando a nova logo oficial e removendo o texto redundante abaixo do botão de entrada.

## Changes

### UI / Login
#### [MODIFY] [LoginScreen.kt](file:///C:/Users/theof/AndroidStudioProjects/Pokemax/app/src/main/java/com/example/pokemax/LoginScreen.kt)
- Adicionado importação para `Image` e `painterResource`.
- Substituído o componente de texto estilizado `PokemaxLogoText` por uma `Image` carregando `R.drawable.pokemax_logo`.
- Removido o rodapé com a frase `"Conexão direta com Banco de Dados de Login"`.

### Resources
#### [NEW] [pokemax_logo.png](file:///C:/Users/theof/AndroidStudioProjects/Pokemax/app/src/main/res/drawable/pokemax_logo.png)
- Adicionada a imagem da logo oficial do Pokemax na pasta de recursos drawable.

## Verification Results

### Automated Tests
- Build do app executado com sucesso (`app:assembleDebug`).
