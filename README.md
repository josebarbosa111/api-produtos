# API de Produtos — laboratório Azure

Projeto didático completo: cadastro e listagem de produtos com HTML, CSS, JavaScript (Fetch API), Java 17, Spring Boot 3.5, Spring Data JPA, MySQL e Maven. O Spring Boot também serve as páginas estáticas; portanto o navegador e a API usam o mesmo domínio e não precisam de CORS. Um único JAR contém o front-end e o back-end.

## 1. Requisitos

- JDK 17 ou 21 (o projeto compila para Java 17).
- Apache Maven 3.6.3 ou superior.
- MySQL 8 e MySQL Workbench (opcional para administrar o banco).
- Azure CLI e uma assinatura do Azure, para o deploy.

Downloads: https://adoptium.net/ | https://maven.apache.org/download.cgi | https://dev.mysql.com/downloads/workbench/ | https://learn.microsoft.com/cli/azure/install-azure-cli

Verifique no terminal:

```powershell
java -version
mvn -version
```

## 2. Criar o banco local

Abra `banco/01-criar-banco.sql` no MySQL Workbench e execute o script. Ele cria o banco `loja` e a tabela `produtos`. O Hibernate também cria/atualiza a tabela automaticamente, mas o banco `loja` precisa existir.

Recomendado: crie um usuário dedicado com uma senha sua, substituindo o exemplo, em vez de utilizar root. Execute como administrador local:

```sql
CREATE USER 'app_loja'@'localhost' IDENTIFIED BY 'SUBSTITUA_POR_UMA_SENHA_FORTE';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON loja.* TO 'app_loja'@'localhost';
```

## 3. Executar localmente (Windows PowerShell)

Abra a pasta que contém `pom.xml` no VS Code, IntelliJ ou terminal. Configure as variáveis no mesmo terminal que iniciará a aplicação:

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/loja?sslMode=DISABLED'
$env:DB_USER = 'app_loja'
$env:DB_PASSWORD = 'SUA_SENHA_LOCAL'
mvn spring-boot:run
```

Se estiver utilizando root, altere DB_USER e DB_PASSWORD para os valores do seu ambiente. Não coloque senhas reais no repositório. A configuração sem TLS é somente para MySQL na própria máquina. No Bash, utilize `export DB_USER='app_loja'`, etc.

Abra pelo servidor Spring Boot, e não pelo Live Server ou abrindo o HTML diretamente:

- Cadastro: http://localhost:8080/
- Listagem: http://localhost:8080/produtos.html
- API (JSON): http://localhost:8080/api/produtos

Cadastre um teclado de R$ 89,90 e quantidade 10. Confira a lista. No Workbench execute `SELECT * FROM loja.produtos;` para confirmar a persistência.

## 4. Testar a API

| Método | Endpoint | Resultado |
| --- | --- | --- |
| POST | /api/produtos | 201 Created, com o produto cadastrado |
| GET | /api/produtos | 200 OK, com uma lista JSON |
| POST inválido | /api/produtos | 400 Bad Request |

No Postman, envie POST para `http://localhost:8080/api/produtos`, Body → raw → JSON:

```json
{"nome":"Mouse USB","preco":49.90,"quantidade":15}
```

Depois envie GET ao mesmo endereço. Os dados são retornados diretamente do banco via JPA. A API valida nome obrigatório, preço não negativo com até duas casas decimais e quantidade inteira não negativa. A listagem usa textContent para não executar HTML fornecido como nome de produto.

## 5. Build e testes

Pare a execução local com Ctrl+C, se estiver usando o mesmo terminal.

```powershell
mvn clean package
```

O comando executa os testes incluídos (com H2 em memória, sem exigir MySQL) e gera o JAR executável:

`target/api-produtos-1.0.0.jar`

Não envie o arquivo `.jar.original` caso apareça. Para executar localmente o JAR, mantendo as variáveis acima:

```powershell
java -jar target/api-produtos-1.0.0.jar
```

Valide novamente cadastro e consulta. Os testes H2 não substituem esse teste de integração com MySQL real.

## 6. Criar o Azure Database for MySQL — Flexible Server

1. Entre em https://portal.azure.com e crie um grupo de recursos, por exemplo `rg-aula-java`.
2. Crie Azure Database for MySQL — Flexible Server. Escolha uma região e SKU disponíveis para sua assinatura. Verifique o custo antes de criar.
3. Configure um usuário administrador e senha forte. Para este laboratório, escolha acesso público com firewall restrito aos IPs necessários (não abra para todos os IPs).
4. Na área de rede do MySQL, adicione seu IP público para conectar pelo Workbench. Após criar o App Service, adicione também todos os seus IPs de saída relevantes (incluindo os possíveis IPs de saída se for mudar o plano dentro do ambiente do laboratório). Em produção prefira integração de rede privada e identidade gerenciada quando aplicável.
5. Conecte-se pelo Workbench ao endereço `SEU-SERVIDOR.mysql.database.azure.com`, porta 3306, com o usuário administrador. Mantenha TLS ativado e valide o certificado com as autoridades confiáveis conforme a documentação do Azure.
6. Execute `banco/01-criar-banco.sql` no servidor Azure, para criar o banco e a tabela.
7. Crie uma conta dedicada no MySQL do Azure (substitua a senha; não utilize a senha do exemplo):

```sql
CREATE USER 'app_loja'@'%' IDENTIFIED BY 'SUBSTITUA_POR_UMA_SENHA_FORTE' REQUIRE SSL;
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON loja.* TO 'app_loja'@'%';
```

O `%` permite autenticação de hosts autorizados pelo firewall; não abre o firewall por si só. Para produção, restrinja mais o acesso e utilize migrações com uma conta separada.

## 7. Criar o App Service

No portal, crie um **Aplicativo Web** com estas configurações:

- Grupo: rg-aula-java (ou o seu).
- Nome: um nome globalmente único, por exemplo api-produtos-aula-SEU-SUFIXO.
- Publicar: Código.
- Pilha: Java, versão 17.
- Servidor Web: Java SE (Spring Boot JAR com Tomcat embutido), não Tomcat externo.
- Sistema operacional: Linux.
- Plano: F1 se disponível e suficiente; confirme disponibilidade e custos de outros planos.

Em Propriedades do App Service, consulte os endereços IP de saída para liberar no firewall do MySQL. Se o aplicativo for movido para outro plano, verifique os endereços novamente.

Em Configurações → Variáveis de ambiente → Configurações do aplicativo, adicione:

| Nome | Valor |
| --- | --- |
| DB_URL | jdbc:mysql://SEU-SERVIDOR.mysql.database.azure.com:3306/loja?sslMode=VERIFY_IDENTITY |
| DB_USER | app_loja |
| DB_PASSWORD | SUA_SENHA_DO_USUARIO_NO_AZURE |

Salve e aplique. Use o host real do servidor MySQL. `VERIFY_IDENTITY` exige TLS, uma CA confiável pelo JDK e correspondência do nome do host. Se houver erro de certificado, consulte a documentação de TLS do Azure e configure a cadeia de confiança do JDK; não desative TLS. O aplicativo lê as variáveis diretamente; não é necessário alterar o código para publicar. Não configure o banco como localhost na nuvem.

## 8. Publicar o JAR

Na pasta do projeto, com o Azure CLI instalado:

```powershell
az login
az webapp deploy --resource-group rg-aula-java --name SEU-NOME-DO-APP --src-path target/api-produtos-1.0.0.jar --type jar
```

Use o nome real do App Service. O Azure App Service Java SE inicia o JAR; normalmente não é necessário configurar um comando de inicialização personalizado. O Spring Boot usa SERVER_PORT quando disponibilizada pelo ambiente (padrão local: 8080).

Na visão geral do App Service, copie o domínio padrão exato. Acesse o domínio HTTPS para cadastro, acrescente `/produtos.html` para listagem e `/api/produtos` para conferir o JSON. Os registros passam a ser salvos no MySQL do Azure.

## 9. Diagnóstico e segurança

- `mvn` não reconhecido: instale Maven, ajuste PATH e reabra o terminal.
- `Unknown database 'loja'`: execute o script no servidor correto.
- `Access denied for user`: confira usuário, senha, host e privilégios.
- `Communications link failure`: confira hostname, firewall e conectividade de rede.
- `PKIX path building failed`: confira certificados e truststore do JDK.
- App Service indisponível: abra Fluxo de logs no portal e verifique a inicialização e conexão ao banco. Ative logs de aplicação se necessário.
- O exemplo não contém autenticação/autorização. Se publicado com acesso público, qualquer pessoa com a URL pode consultar e inserir produtos. Use dados fictícios, restrinja acesso durante a aula e remova o ambiente após a demonstração. Não utilize como sistema de produção.
- `ddl-auto=update` e `show-sql=true` são escolhas didáticas; em produção use migrações versionadas e logging apropriado.
- O App Service e especialmente o MySQL podem gerar cobranças. Ao terminar, exclua os recursos de teste quando não precisar mais deles (isso apaga os dados do banco). Confira antes se o grupo contém somente recursos de laboratório.

## 10. Referências

- https://docs.spring.io/spring-boot/3.5/system-requirements.html
- https://learn.microsoft.com/pt-br/azure/app-service/quickstart-java
- https://learn.microsoft.com/pt-br/azure/app-service/configure-language-java-deploy-run
- https://learn.microsoft.com/pt-br/azure/mysql/flexible-server/connect-java
- https://learn.microsoft.com/en-us/azure/mysql/flexible-server/how-to-connect-tls-ssl

## Estado da entrega

Código-fonte completo e testes de integração incluídos. A sintaxe dos arquivos JavaScript foi verificada. O build e os testes Java precisam ser executados no seu ambiente: a máquina que preparou este ZIP não dispõe de Maven nem de acesso ao Maven Central. Não foi efetuado deploy no Azure nem conexão com um banco real.
