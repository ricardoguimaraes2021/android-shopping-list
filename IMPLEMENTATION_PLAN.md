# Plano de Implementação - Shopping List App

Este plano descreve os passos para construir a aplicação Shopping List seguindo o PRD, após a criação da base no Android Studio.

## 1. Configuração Inicial (Pós-criação base)
- [ ] Verificar `build.gradle.kts` (Project e App)
- [ ] Adicionar dependências:
    - Firebase BoM (Auth, Firestore)
    - Navigation Component (Safe Args)
    - ViewModel & LiveData
    - Coroutines
- [ ] Configurar `google-services.json` (se disponível)

## 2. Camada de Dados (Model & Repository)
- [ ] Criar `data/model/ShoppingItem.kt`
    - Campos: id, name, quantity, category, isCompleted, userId
- [ ] Criar `data/firebase/FirebaseService.kt`
    - Singletons para Auth e Firestore
- [ ] Criar `data/repository/ShoppingRepository.kt`
    - Métodos CRUD: `getAllItems`, `addItem`, `updateItem`, `deleteItem`

## 3. Autenticação (Auth)
- [ ] Criar `ui/auth/AuthViewModel.kt`
    - Lógica de login, registo e logout
- [ ] Criar `ui/auth/LoginFragment.kt` & Layout
- [ ] Criar `ui/auth/RegisterFragment.kt` & Layout

## 4. Funcionalidade Principal (Shopping List)
- [ ] Criar `ui/shoppinglist/ShoppingListViewModel.kt`
    - Lógica de gestão da lista (StateFlow/LiveData)
- [ ] Criar `ui/shoppinglist/ShoppingListAdapter.kt`
    - RecyclerView Adapter com DiffUtil
- [ ] Criar `ui/shoppinglist/ShoppingListFragment.kt` & Layout
    - Exibição da lista, FAB para adicionar
- [ ] Criar `ui/shoppinglist/AddEditItemFragment.kt` & Layout
    - Formulário de edição/criação

## 5. Navegação e Integração
- [ ] Configurar `res/navigation/nav_graph.xml`
    - Definir destinos e ações
- [ ] Atualizar `MainActivity.kt`
    - Configurar NavHostFragment e controlo de autenticação

## 6. Validação
- [ ] Verificar regras de segurança Firestore
- [ ] Testar fluxo completo: Registo -> Login -> Adicionar Item -> Editar -> Remover -> Logout

