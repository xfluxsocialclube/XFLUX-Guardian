# XFLUX Guardian — fundação da nuvem

## Escolha inicial
A primeira arquitetura de nuvem será preparada para Supabase (Auth + PostgreSQL + Storage privado). A conta/projeto Supabase ainda precisa ser criado pelo proprietário; nenhum segredo ou chave foi incluído no repositório.

## Dados previstos
- `guardian_devices`: aparelhos vinculados à conta, instalação e estado de revogação.
- `guardian_events`: eventos, horário, coordenadas, precisão e horário real da posição.
- `guardian_media`: metadados das imagens elegíveis, sem tornar os arquivos públicos.
- Storage `guardian-evidence`: bucket privado para evidências enviadas pelo aparelho.

## Segurança aplicada na migração
- Row Level Security habilitada nas três tabelas.
- Leitura limitada ao proprietário autenticado.
- Eventos e mídias só podem ser inseridos por uma conta autenticada que possua o aparelho ativo.
- Arquivos ficam em bucket privado e cada usuário só acessa a própria pasta.
- Nenhuma chave service-role deve ser distribuída no APK ou no navegador.

## Fluxo de sincronização a implementar
1. Proprietário cria conta e confirma e-mail.
2. App autentica usando o fluxo oficial do Supabase Auth.
3. App registra um identificador aleatório de instalação e vincula o aparelho à conta.
4. Eventos locais entram numa fila persistente.
5. Quando houver rede, o app envia os eventos; só marca como sincronizados após resposta de sucesso.
6. Imagens só serão enviadas quando elegíveis e dentro do limite configurado pelo proprietário.
7. Portal web lista dispositivos, eventos e metadados; links para imagens devem ser URLs assinadas de curta duração.

## Regras de privacidade
- Não armazenar senha bancária, PIN, token ou código de autenticação.
- Não coletar conteúdo de aplicativos de terceiros.
- Não ativar câmera escondida. Imagens são apenas arquivos de mídia elegíveis acessíveis com as permissões concedidas.
- A localização deve guardar precisão e idade da posição. Nunca exibir uma posição antiga como atual.
- O proprietário deve poder revogar um aparelho e excluir seus dados.

## Pendências antes de conectar o APK
- Criar o projeto Supabase e obter URL + chave publicável/anon.
- Configurar autenticação por e-mail.
- Implementar cliente Android e armazenamento seguro da sessão.
- Implementar fila offline com WorkManager e retry com backoff.
- Criar testes das políticas RLS usando duas contas diferentes.
- Criar portal web e fluxo de URLs assinadas.

## Aplicar a migração
No painel Supabase, abrir SQL Editor e executar o conteúdo de `supabase/migrations/202612120001_guardian_cloud.sql`.
