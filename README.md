# Kotlin Shop 🛒

Aplicação móvel nativa Android desenvolvida em Kotlin - uma loja online com catálogo de produtos, carrinho de compras e gestão de inventário, com sincronização em tempo real através do Firebase.

## 📋 Sobre o Projeto

A **Kotlin Shop** é uma aplicação de e-commerce que permite aos utilizadores navegar por um catálogo de produtos, adicionar itens ao carrinho e finalizar compras. Inclui também um painel de administração para gestão de produtos.

## ✨ Funcionalidades

### Autenticação
- ✅ Registo de novos utilizadores (Email/Password)
- ✅ Login com validação
- ✅ Logout seguro
- ✅ Persistência de sessão

### Loja (Catálogo)
- ✅ Visualização de produtos em grelha
- ✅ Imagens dos produtos
- ✅ Preços e informação de stock
- ✅ Adicionar produtos ao carrinho
- ✅ Indicação de produtos esgotados

### Carrinho de Compras
- ✅ Ver itens no carrinho
- ✅ Alterar quantidades (+/-)
- ✅ Remover itens
- ✅ Cálculo automático de totais
- ✅ Checkout com confirmação
- ✅ Atualização automática de stock

### Gestão de Produtos (Admin)
- ✅ Adicionar novos produtos
- ✅ Upload de imagens de produtos
- ✅ Definir preço, stock e categoria
- ✅ Eliminar produtos
- ✅ Visualização de produtos registados

### Interface
- ✅ Design moderno Material Design
- ✅ Navegação por Bottom Navigation Bar
- ✅ Cards de produtos atrativos
- ✅ Estados vazios informativos
- ✅ Loading indicators

## 🏗️ Arquitetura

A aplicação segue a arquitetura **MVVM** (Model-View-ViewModel):

```
app/
├── data/
│   ├── model/          # Product, CartItem, Order
│   ├── firebase/       # FirebaseService
│   ├── local/          # ImageStorage (armazenamento local)
│   └── repository/     # StoreRepository, AuthRepository
├── ui/
│   ├── auth/           # Login, Register
│   └── store/          # Catalog, Cart, Admin
└── MainActivity.kt
```

## 🛠️ Tecnologias Utilizadas

- **Linguagem**: Kotlin 100%
- **UI Framework**: XML Views com ViewBinding
- **Arquitetura**: MVVM (Model-View-ViewModel)
- **Navegação**: Jetpack Navigation Component
- **Assincronismo**: Kotlin Coroutines & Flow
- **Backend**: 
  - Firebase Authentication
  - Firebase Firestore (Real-time Database)
- **Imagens**: Coil (carregamento de imagens)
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

// Image Loading
implementation("io.coil-kt:coil:2.5.0")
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
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Produtos
    match /products/{productId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update, delete: if request.auth != null && resource.data.createdBy == request.auth.uid;
    }
    
    // Carrinho
    match /cart_items/{cartId} {
      allow read, write: if request.auth != null && 
        (resource == null || resource.data.userId == request.auth.uid);
      allow create: if request.auth != null && request.resource.data.userId == request.auth.uid;
    }
    
    // Encomendas
    match /orders/{orderId} {
      allow read: if request.auth != null && resource.data.userId == request.auth.uid;
      allow create: if request.auth != null && request.resource.data.userId == request.auth.uid;
    }
  }
}
```

4. **Ative a Autenticação**
   - No Firebase Console, vá a Authentication > Sign-in method
   - Ative o método "Email/Password"

5. **Sync e Build**
   - Abra o projeto no Android Studio
   - Faça Sync do Gradle
   - Execute a app

## 📱 Ecrãs da Aplicação

### 🔐 Login/Registo
- Autenticação segura via Firebase
- Validação de campos em tempo real

### 🏪 Loja
- Grelha de produtos com imagens
- Preços e disponibilidade
- Botão de adicionar ao carrinho

### 🛒 Carrinho
- Lista de itens selecionados
- Controles de quantidade
- Resumo e total da compra
- Botão de checkout

### ⚙️ Gerir Produtos
- Formulário de adicionar produto
- Upload de imagem
- Lista de produtos existentes
- Opção de eliminar

## 📄 Estrutura do Projeto

```
KotlinShop/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/shoppinglist/
│   │   │   ├── data/
│   │   │   │   ├── model/
│   │   │   │   │   ├── Product.kt
│   │   │   │   │   ├── CartItem.kt
│   │   │   │   │   └── Order.kt
│   │   │   │   ├── firebase/
│   │   │   │   │   └── FirebaseService.kt
│   │   │   │   ├── local/
│   │   │   │   │   └── ImageStorage.kt
│   │   │   │   └── repository/
│   │   │   │       ├── AuthRepository.kt
│   │   │   │       └── StoreRepository.kt
│   │   │   ├── ui/
│   │   │   │   ├── auth/
│   │   │   │   │   ├── AuthViewModel.kt
│   │   │   │   │   ├── LoginFragment.kt
│   │   │   │   │   └── RegisterFragment.kt
│   │   │   │   └── store/
│   │   │   │       ├── StoreViewModel.kt
│   │   │   │       ├── CatalogFragment.kt
│   │   │   │       ├── CartFragment.kt
│   │   │   │       ├── AdminProductsFragment.kt
│   │   │   │       └── Adapters...
│   │   │   └── MainActivity.kt
│   │   └── res/
│   │       ├── layout/
│   │       ├── navigation/
│   │       ├── menu/
│   │       ├── drawable/
│   │       └── values/
│   └── build.gradle.kts
└── README.md
```

## 🎨 Design

Paleta de cores moderna:
- **Primary**: Azul (#2196F3)
- **Background**: Cinza claro (#F8F9FE)
- **Surface**: Branco (#FFFFFF)
- **Success**: Verde (#10B981)
- **Error**: Vermelho (#EF4444)

## 🔒 Segurança

- Autenticação via Firebase Authentication
- Regras de segurança no Firestore
- Cada utilizador só acede aos seus dados
- Validação no cliente e servidor

## 📝 Licença

Este projeto foi desenvolvido como parte de um projeto académico.

## 👨‍💻 Autor

**Ricardo Guimarães**

---

**Versão**: 2.0  
**Última atualização**: Dezembro 2024
