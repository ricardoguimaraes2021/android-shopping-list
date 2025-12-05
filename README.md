# Shopping List App 📱

Aplicação móvel nativa Android desenvolvida em Kotlin para gestão de listas de compras com sincronização em tempo real através do Firebase.

## 📋 Sobre o Projeto

A **Shopping List App** é uma aplicação que permite aos utilizadores gerir as suas listas de compras de forma eficiente, com autenticação segura e sincronização em tempo real. Os dados são guardados na nuvem (Firebase Firestore), garantindo acesso em múltiplos dispositivos.

## ✨ Funcionalidades

### Autenticação
- ✅ Registo de novos utilizadores (Email/Password)
- ✅ Login com validação
- ✅ Logout seguro
- ✅ Persistência de sessão

### Gestão de Itens
- ✅ Adicionar itens (nome, quantidade, categoria)
- ✅ Editar itens existentes
- ✅ Remover itens
- ✅ Marcar itens como comprados
- ✅ Controle de quantidade com botões +/-
- ✅ Visualização em tempo real

### Interface Moderna
- ✅ Design moderno inspirado em Material Design
- ✅ Cards com visual diferenciado para itens comprados
- ✅ Empty state quando a lista está vazia
- ✅ Contador de itens pendentes
- ✅ Animações e transições suaves

## 🏗️ Arquitetura

A aplicação segue a arquitetura **MVVM** (Model-View-ViewModel) para garantir separação de responsabilidades e testabilidade:

```
app/
├── data/
│   ├── model/          # Modelos de dados
│   ├── firebase/       # Serviços Firebase
│   └── repository/     # Repositórios (camada de dados)
├── ui/
│   ├── auth/           # Ecrãs de autenticação
│   └── shoppinglist/   # Ecrãs da lista de compras
└── MainActivity.kt     # Activity principal
```

## 🛠️ Tecnologias Utilizadas

- **Linguagem**: Kotlin 100%
- **UI Framework**: XML Views com ViewBinding
- **Arquitetura**: MVVM (Model-View-ViewModel)
- **Navegação**: Jetpack Navigation Component com Safe Args
- **Assincronismo**: Kotlin Coroutines & Flow
- **Backend**: 
  - Firebase Authentication
  - Firebase Firestore (Real-time Database)
- **UI Components**: Material Design Components

## 📦 Dependências Principais

```kotlin
// Firebase
implementation(platform("com.google.firebase:firebase-bom:32.7.2"))
implementation("com.google.firebase:firebase-auth-ktx")
implementation("com.google.firebase:firebase-firestore-ktx")

// Navigation
implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
implementation("androidx.navigation:navigation-ui-ktx:2.7.7")

// ViewModel & LiveData
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4")
implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.9.4")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
```

## 🚀 Como Executar

### Pré-requisitos
- Android Studio Hedgehog ou superior
- JDK 11 ou superior
- Android SDK 24+ (Android 7.0 Nougat)
- Conta Firebase configurada

### Configuração

1. **Clone o repositório**
```bash
git clone https://github.com/ricardoguimaraes2021/android-shopping-list.git
cd android-shopping-list
```

2. **Configure o Firebase**
   - Crie um projeto no [Firebase Console](https://console.firebase.google.com/)
   - Adicione uma app Android com package name: `com.example.shoppinglist`
   - Descarregue o ficheiro `google-services.json`
   - Coloque o ficheiro em `app/google-services.json`

3. **Configure as regras do Firestore**
   - No Firebase Console, vá a Firestore Database > Rules
   - Aplique as seguintes regras:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /shopping_items/{itemId} {
      allow read: if request.auth != null && resource.data.userId == request.auth.uid;
      allow create: if request.auth != null && request.resource.data.userId == request.auth.uid;
      allow update, delete: if request.auth != null && resource.data.userId == request.auth.uid;
    }
  }
}
```

4. **Ative a Autenticação**
   - No Firebase Console, vá a Authentication > Sign-in method
   - Ative o método "Email/Password"

5. **Sync e Build**
   - Abra o projeto no Android Studio
   - Faça Sync do Gradle (File > Sync Project with Gradle Files)
   - Execute a app (Run > Run 'app')

## 📱 Screenshots

### Ecrã de Login
- Interface limpa com logo e campos de autenticação
- Validação em tempo real

### Lista de Compras
- Cards modernos para cada item
- Controles de quantidade interativos
- Visual diferenciado para itens comprados
- Contador de itens pendentes

### Adicionar/Editar Item
- Formulário intuitivo
- Controles de quantidade com botões +/-
- Campo de categoria opcional

## 🎨 Design

A aplicação utiliza uma paleta de cores moderna:
- **Primary**: Azul (#2196F3)
- **Background**: Cinza claro (#F8F9FE)
- **Surface**: Branco (#FFFFFF)
- **Text Primary**: Preto escuro (#1A1A2E)
- **Text Secondary**: Cinza (#6B7280)

## 📄 Estrutura do Projeto

```
ShoppingList/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/shoppinglist/
│   │   │   │   ├── data/
│   │   │   │   │   ├── model/
│   │   │   │   │   │   └── ShoppingItem.kt
│   │   │   │   │   ├── firebase/
│   │   │   │   │   │   └── FirebaseService.kt
│   │   │   │   │   └── repository/
│   │   │   │   │       ├── AuthRepository.kt
│   │   │   │   │       └── ShoppingRepository.kt
│   │   │   │   ├── ui/
│   │   │   │   │   ├── auth/
│   │   │   │   │   │   ├── AuthViewModel.kt
│   │   │   │   │   │   ├── LoginFragment.kt
│   │   │   │   │   │   └── RegisterFragment.kt
│   │   │   │   │   └── shoppinglist/
│   │   │   │   │       ├── ShoppingListViewModel.kt
│   │   │   │   │       ├── ShoppingListAdapter.kt
│   │   │   │   │       ├── ShoppingListFragment.kt
│   │   │   │   │       └── AddEditItemFragment.kt
│   │   │   │   └── MainActivity.kt
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   ├── navigation/
│   │   │   │   ├── drawable/
│   │   │   │   └── values/
│   │   │   └── AndroidManifest.xml
│   │   └── google-services.json
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml
├── build.gradle.kts
├── PRD.md
├── IMPLEMENTATION_PLAN.md
└── README.md
```

## 🔒 Segurança

- Autenticação através do Firebase Authentication
- Regras de segurança no Firestore garantem que cada utilizador só acede aos seus próprios dados
- Validação de dados no cliente e servidor

## 📝 Licença

Este projeto foi desenvolvido como parte de um projeto académico.

## 👨‍💻 Autor

**Ricardo Guimarães**

## 🙏 Agradecimentos

- Firebase pela plataforma de backend
- Google pelo Material Design
- Comunidade Android pelo suporte e documentação

---

**Versão**: 1.0  
**Última atualização**: Dezembro 2024

