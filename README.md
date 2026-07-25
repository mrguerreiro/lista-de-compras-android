<div align="center">

# 🛒 Lista de Compras

**App Android de lista de compras _compartilhada em tempo real_ entre vários celulares.**

Um celular cria a lista, os outros abrem a mesma lista e adicionam o que precisam —
tudo sincroniza sozinho pela nuvem.

Serve tanto para **uso doméstico** quanto para **uso em empresas**.

<br/>

![Platform](https://img.shields.io/badge/Platform-Android%207%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Backend-Firebase%20Firestore-FFCA28?logo=firebase&logoColor=black)
![License](https://img.shields.io/badge/License-MIT-blue)

</div>

---

## 📖 Índice

- [Sobre](#-sobre)
- [Funcionalidades](#-funcionalidades)
- [Telas](#-telas)
- [Como funciona (arquitetura)](#-como-funciona-arquitetura)
- [Tecnologias](#-tecnologias)
- [Como rodar](#-como-rodar)
- [Testando o compartilhamento](#-testando-o-compartilhamento)
- [Estrutura do projeto](#-estrutura-do-projeto)
- [Roadmap](#-roadmap)
- [Licença](#-licença)

---

## ✨ Sobre

**Lista de Compras** resolve um problema clássico de casa: cada pessoa precisa de
coisas diferentes e ninguém lembra de tudo na hora de ir ao mercado.

Aqui, **uma pessoa cria a lista** e todas as outras — em celulares diferentes —
abrem a mesma lista e vão adicionando itens. O resultado é **uma única lista
com tudo o que cada um precisa**, atualizada em tempo real graças ao
Firebase Firestore.

O mesmo mecanismo atende dois cenários:

- **Em casa** — a família monta junta a lista do mercado. Cada um adiciona o que
  está faltando de onde estiver, e quem for ao supermercado leva tudo numa lista só.
- **Na empresa** — equipes montam listas compartilhadas de compras: material de
  escritório, insumos, itens de copa, reposição de estoque. Cada setor adiciona o
  que precisa, o responsável pela compra enxerga a lista consolidada em tempo real
  e vai marcando o que já foi comprado. Como cada item mostra **quem pediu**, fica
  fácil tirar dúvida sobre qualquer pedido.

## 🚀 Funcionalidades

- ✅ **Criar listas** de compras com nome e autor.
- ✅ **Compartilhamento automático** entre todos os aparelhos conectados ao mesmo projeto.
- ✅ **Sincronização em tempo real** — o item que um adiciona aparece no outro em segundos.
- ✅ **Identificação de quem adicionou** cada item (`por Fulano`).
- ✅ **Quantidade** por item.
- ✅ **Marcar como comprado** (risca o item) e **remover**.
- ✅ **Excluir listas** inteiras.
- ✅ **Seu nome fica salvo** no aparelho.
- ✅ **Funciona offline** com cache local do Firestore (sincroniza quando a rede volta).

## 📱 Telas

| Tela inicial | Lista de casa | Lista da empresa |
| :---: | :---: | :---: |
| <img src="docs/home.png" width="240" alt="Tela inicial com as listas ativas" /> | <img src="docs/casa.png" width="240" alt="Itens da lista Mercado da Semana" /> | <img src="docs/empresa.png" width="240" alt="Itens da lista Material de Escritório" /> |

- **Tela inicial:** campo _Seu nome_, criação de novas listas e as
  **Listas Ativas** (compartilhadas na nuvem).
- **Tela da lista:** adicionar item + quantidade, marcar como comprado, remover,
  e ver quem adicionou cada coisa. Os itens já comprados aparecem riscados.

## 🧩 Como funciona (arquitetura)

O app segue uma arquitetura simples em camadas com **Repository + ViewModel + Compose**,
usando **fluxos reativos (`Flow`/`StateFlow`)** ligados aos _snapshots_ em tempo real
do Firestore.

```
┌────────────────────┐     observa (Flow)     ┌──────────────────┐
│   UI (Compose)     │ ◀───────────────────── │   AppViewModel   │
│ Home / Detalhes    │     ações (create...)  │  (StateFlow)     │
└────────────────────┘ ─────────────────────▶ └────────┬─────────┘
                                                        │
                                              addSnapshotListener
                                                        │
                                              ┌─────────▼─────────┐
                                              │  ListRepository   │
                                              │  Firebase Firestore
                                              └─────────┬─────────┘
                                                        │  nuvem
                              ┌─────────────────────────┼─────────────────────────┐
                          📱 Celular A               ☁️ Firestore              📱 Celular B
```

### Modelo de dados no Firestore

```
shopping_lists (coleção)
  └─ {listId} : { name, owner, createdAt }
        └─ items (subcoleção)
              └─ {itemId} : { name, quantity, addedBy, done, createdAt }
```

## 🛠️ Tecnologias

| Camada | Tecnologia |
| --- | --- |
| Linguagem | **Kotlin 2.1** |
| UI | **Jetpack Compose** (Material 3) |
| Estado | **ViewModel** + **StateFlow** / **Coroutines** |
| Backend / Sync | **Firebase Firestore** (tempo real) |
| Build | **Gradle (Kotlin DSL)**, AGP 8.7 |
| Mín. Android | **API 24 (Android 7.0)** • target/compile **API 35** |

## ⚙️ Como rodar

> Pré-requisitos: **Android Studio** (Ladybug+), um **celular** com depuração USB
> ou um **emulador com Google Play**, e uma conta **Firebase** (grátis).

> [!NOTE]
> **Projeto Firebase em uso pelo autor:** `lista-de-compras-52d3d`, com o Firestore
> em `southamerica-east1`. O `app/google-services.json` correspondente **não é
> versionado** (está no `.gitignore`, porque contém as chaves do projeto).
>
> Ou seja: se você clonou este repositório, **o app não compila até você seguir os
> passos abaixo** e gerar o seu próprio `google-services.json`. Cada instalação
> aponta para um projeto Firebase próprio — as listas só são compartilhadas entre
> aparelhos que usam o **mesmo** projeto.

### 1. Criar o projeto no Firebase
1. Acesse o [Firebase Console](https://console.firebase.google.com) → **Adicionar projeto**.
2. Dê um nome e conclua (pode desligar o Analytics).

### 2. Registrar o app Android
1. No projeto, clique no ícone **Android**.
2. Em **Nome do pacote**, use exatamente:
   ```
   com.wilboor.listacompras
   ```
3. **Baixe o `google-services.json`** e coloque em `app/google-services.json`.
   > O arquivo `app/google-services.json.template` é só um exemplo — vale o real que você baixou.

### 3. Ativar o Firestore
1. **Build → Firestore Database → Criar banco de dados** (escolha uma região, ex.: `southamerica-east1`).
2. Comece em **modo de teste**, ou cole as regras de [`firestore.rules`](firestore.rules)
   em **Firestore → Regras** e publique.

Se preferir a linha de comando, o repositório já traz `firebase.json` e `.firebaserc`.
Ajuste o ID do projeto no `.firebaserc` e publique as regras com:

```bash
firebase deploy --only firestore:rules
```

### 4. Compilar
1. **File → Open** e selecione a pasta do projeto.
2. Aguarde o **Gradle Sync** (baixa o Gradle 8.11.1 e as dependências).
3. **Run ▶**.

## 🔄 Testando o compartilhamento

1. Instale o app em **dois celulares** (mesmo APK, mesmo projeto Firebase).
2. No **Celular A**: digite seu nome → crie uma lista.
3. No **Celular B**: a lista aparece em **Listas Ativas** em segundos → abra e adicione itens.
4. No **Celular A**: os itens do B aparecem sozinhos. 🎉

## 📂 Estrutura do projeto

```
Lista de compras Android/
├─ app/
│  ├─ build.gradle.kts
│  ├─ google-services.json        ← você adiciona (não versionado)
│  └─ src/main/
│     ├─ AndroidManifest.xml
│     ├─ java/com/wilboor/listacompras/
│     │  ├─ MainActivity.kt
│     │  ├─ data/         → Models.kt, ListRepository.kt
│     │  └─ ui/           → AppViewModel, HomeScreen, ListDetailScreen, Components, theme
│     └─ res/
├─ firestore.rules                ← regras de segurança do Firestore
├─ build.gradle.kts • settings.gradle.kts • gradle.properties
└─ README.md
```

## 🗺️ Roadmap

- [ ] **Login com Firebase Auth** e listas privadas por usuário/grupo.
- [ ] **Convite por código/link** para entrar numa lista específica.
- [ ] Ordenar itens (comprados no fim) e categorias.
- [ ] Ícone adaptativo e tema claro/escuro.
- [ ] Notificações quando alguém adiciona um item.

> ⚠️ **Nota de segurança:** por padrão não há login — quem tiver o app conectado
> ao seu projeto Firebase vê e edita as listas. Ótimo para uso em família.
> Para abrir ao público, implemente o **Firebase Auth** e restrinja as regras.

## 📄 Licença

Distribuído sob a licença **MIT**. Veja [`LICENSE`](LICENSE).

---

<div align="center">
Feito com ☕ e Kotlin.
</div>
