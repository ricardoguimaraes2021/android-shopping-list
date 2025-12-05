# Product Requirements Document (PRD) - Shopping List App

## 1. Visão Geral
**Nome do Produto:** Shopping List App
**Versão:** 1.0
**Data:** 04/12/2025
**Status:** Em Desenvolvimento/Beta

### Resumo Executivo
A "Shopping List App" é uma aplicação móvel nativa Android desenvolvida em Kotlin que permite aos utilizadores gerir as suas listas de compras de forma eficiente. A aplicação oferece autenticação segura, sincronização em tempo real e persistência de dados na nuvem, garantindo que os utilizadores tenham acesso às suas listas em qualquer dispositivo Android.

## 2. Objetivos do Produto
1. **Facilitar a gestão de compras**: Permitir adicionar, editar e remover itens rapidamente.
2. **Acesso Ubíquo**: Garantir que os dados estão sincronizados na nuvem e acessíveis em múltiplos dispositivos.
3. **Segurança**: Proteger os dados do utilizador através de autenticação robusta.
4. **Experiência de Utilizador Fluida**: Oferecer uma interface intuitiva e reativa seguindo os princípios de Material Design.

## 3. Público-Alvo (Personas)
*   **O Organizador Doméstico**: Responsável pelas compras da casa, precisa de uma lista fiável e fácil de atualizar enquanto verifica a despensa.
*   **O Estudante Partilhado**: Vive em casa partilhada e precisa de manter uma lista de compras pessoal.

## 4. Histórias de Utilizador
1.  "Como utilizador, quero criar uma conta com o meu email para que os meus dados sejam guardados de forma segura."
2.  "Como utilizador, quero fazer login para aceder à minha lista de compras existente."
3.  "Como utilizador, quero adicionar um item à lista (com nome, quantidade e categoria) para não me esquecer de o comprar."
4.  "Como utilizador, quero marcar itens como 'comprados' para saber o que já tenho no carrinho."
5.  "Como utilizador, quero editar um item caso me tenha enganado na quantidade ou nome."
6.  "Como utilizador, quero remover itens que já não preciso ou que comprei por engano."
7.  "Como utilizador, quero ver a minha lista atualizada em tempo real se a alterar noutro dispositivo."

## 5. Requisitos Funcionais

### 5.1 Autenticação
*   **Registo**: O sistema deve permitir o registo de novos utilizadores usando Email e Password.
    *   Validação: Email válido, password mínima de 6 caracteres, confirmação de password.
*   **Login**: O sistema deve permitir o login de utilizadores registados.
*   **Logout**: O utilizador deve poder terminar a sessão.
*   **Persistência de Sessão**: O utilizador deve permanecer logado ao fechar e reabrir a app.

### 5.2 Gestão de Itens (CRUD)
*   **Listagem**: Exibir todos os itens do utilizador logado.
    *   Itens comprados devem aparecer rasurados ou diferenciados visualmente.
*   **Adição**: Formulário para inserir Nome (obrigatório), Quantidade (padrão 1) e Categoria (opcional).
*   **Edição**: Possibilidade de alterar todos os campos de um item existente.
*   **Remoção**: Possibilidade de apagar um item da lista.
*   **Marcação**: Checkbox para alternar o estado de "comprado" do item.

### 5.3 Sincronização
*   Os dados devem ser guardados no Firebase Firestore.
*   As alterações devem ser refletidas quase instantaneamente (real-time updates).
*   Cada utilizador só tem acesso aos seus próprios dados (regras de segurança).

## 6. Requisitos Não Funcionais
*   **Desempenho**: A lista deve carregar em menos de 2 segundos numa conexão 4G.
*   **Usabilidade**: Interface limpa seguindo Material Design 3 (ou compatível).
*   **Compatibilidade**: Suporte para Android 7.0 (Nougat) ou superior (Min SDK 24).
*   **Arquitetura**: MVVM (Model-View-ViewModel) para separação de responsabilidades e testabilidade.
*   **Linguagem**: 100% Kotlin.

## 7. Interface do Utilizador (UI)
*   **Ecrã de Login/Registo**: Campos claros, feedback de erro visível, botão de ação primário.
*   **Ecrã Principal (Lista)**:
    *   FAB (Floating Action Button) para adicionar itens.
    *   RecyclerView para a lista de itens.
    *   Menu de opções na Toolbar para Logout.
*   **Ecrã de Detalhe (Adicionar/Editar)**: Formulário simples com validação.

## 8. Arquitetura Técnica
*   **Linguagem**: Kotlin
*   **Framework UI**: XML Views (ViewBinding)
*   **Arquitetura**: MVVM
*   **Injeção de Dependência**: Manual (ou Hilt numa fase futura)
*   **Navegação**: Jetpack Navigation Component
*   **Assincronismo**: Kotlin Coroutines & Flow
*   **Backend**: Firebase (Auth + Firestore)

## 9. Métricas de Sucesso
*   Sucesso no build e execução da app sem erros (Crash-free users > 99%).
*   Tempo de resposta da base de dados < 1s.
*   Feedback positivo do "cliente" (neste caso, o professor/avaliador) quanto à estrutura e funcionalidade.

