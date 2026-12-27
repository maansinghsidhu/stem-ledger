# Política de Privacidade — StemLedger

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço:** 89 Queens Head Road, Birmingham, UK  
**E-mail de Contato:** maanindersinghsidhu@gmail.com  
**ID do Pacote:** `com.northfield.stemledger`

## 1. Armazenamento Local (Local-First)
O StemLedger armazena seus eventos de casamento, receitas florais, variedades de hastes e listas de separação localmente no seu dispositivo usando Android Room e DataStore. O uso básico offline não exige conta, login e não coleta dados pessoais.

## 2. Login Opcional com Google e Backup na Nuvem
Se você optar opcionalmente por fazer login com o Google nas Ferramentas de Estúdio, o StemLedger usa o Google Credential Manager e o Firebase Authentication (isolado por locatário) para sincronizar seus registros estúdios para seu caminho privado no Cloud Firestore (`/users/{uid}/...`). Nenhum dado é compartilhado com anunciantes ou corretores de dados terceiros.

## 3. Análise Opcional de Documentos e Fotos por IA
Quando assinantes Pro selecionam uma fatura em PDF ou foto de inspiração através do seletor de fotos do Android, o arquivo é enviado apenas a seu pedido explícito através do Firebase AI Logic (`gemini-2.5-flash`) para extrair nomes de hastes, tamanhos de maço e preços. O StemLedger solicita zero permissões amplas de armazenamento ou galeria de mídia.

## 4. Assinaturas e Pagamentos
Assinaturas in-app e atualizações vitalícias são processadas com segurança pelo Google Play Billing. A Northfield Software LTD nunca recebe ou armazena os dados dos seus cartões de pagamento.

## 5. Exclusão de Dados e Suporte
Você pode sair da conta, limpar o armazenamento local do aplicativo ou solicitar a exclusão dos seus registros sincronizados na nuvem a qualquer momento enviando um e-mail para `maanindersinghsidhu@gmail.com`.