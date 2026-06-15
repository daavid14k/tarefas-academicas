# 📚 Gerenciamento de Tarefas Acadêmicas

Sistema CRUD desenvolvido com **Spring Boot**, **Spring Data JPA**, **Thymeleaf** e **MySQL**.

---

## 🛠️ Tecnologias

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- Thymeleaf
- MySQL
- Maven

---

## ⚙️ Como configurar e rodar

### 1. Pré-requisitos
- Java 17+
- Maven
- MySQL rodando localmente

### 2. Criar o banco de dados
Abra o MySQL e execute:
```sql
CREATE DATABASE tarefas_db;
```

### 3. Configurar credenciais
Abra o arquivo:
```
src/main/resources/application.properties
```
E altere a senha:
```properties
spring.datasource.password=sua_senha_aqui
```

### 4. Rodar o projeto
No terminal, dentro da pasta do projeto:
```bash
mvn spring-boot:run
```

### 5. Acessar no navegador
```
http://localhost:8080/tarefas
```

---

## 📁 Estrutura do Projeto

```
tarefas-academicas/
├── src/main/java/com/exemplo/tarefas/
│   ├── TarefasApplication.java       ← Classe principal
│   ├── controller/
│   │   └── TarefaController.java     ← Rotas HTTP
│   ├── model/
│   │   └── Tarefa.java               ← Entidade JPA
│   ├── repository/
│   │   └── TarefaRepository.java     ← Acesso ao banco
│   └── service/
│       └── TarefaService.java        ← Regras de negócio
├── src/main/resources/
│   ├── templates/
│   │   ├── lista-tarefas.html        ← Tela de listagem
│   │   └── form-tarefa.html          ← Formulário
│   └── application.properties        ← Configurações
└── pom.xml                           ← Dependências Maven
```

---

## 🗺️ Rotas disponíveis

| Método | Rota                  | Descrição              |
|--------|-----------------------|------------------------|
| GET    | /tarefas/lista        | Listar todas as tarefas|
| GET    | /tarefas/nova         | Formulário nova tarefa |
| GET    | /tarefas/editar/{id}  | Formulário edição      |
| POST   | /tarefas/salvar       | Salvar tarefa          |
| GET    | /tarefas/excluir/{id} | Excluir tarefa         |
