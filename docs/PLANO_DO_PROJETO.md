# XFLUX Guardian — plano e decisões do projeto

Atualizado em 12/12/2026.

## Objetivo
Aplicativo Android antirroubo com painel web do proprietário, priorizando preservar evidências e facilitar a recuperação do aparelho antes de recorrer ao bloqueio total ou à restauração.

## Fluxo de resposta ao roubo
1. **Preparação:** proprietário cadastra o aparelho, concede permissões e ativa a proteção.
2. **Recuperação:** preservar o uso do aparelho quando isso não aumentar o risco, sincronizar eventos e localizações disponíveis e manter histórico na nuvem.
3. **Proteção de contas:** oferecer central de emergência com orientações e canais oficiais para bancos, operadoras, Google e serviços importantes. Não armazenar senhas, PINs ou tokens bancários.
4. **Bloqueio:** proprietário pode solicitar bloqueio remoto quando houver mecanismo Android compatível.
5. **Último recurso:** apagamento remoto/restauração somente mediante decisão do proprietário.

## Registros e evidências desejados
- Eventos de alteração/remoção/troca de SIM, quando o Android e o fabricante entregarem os eventos.
- Reinicialização e retomada, respeitando as restrições do Android.
- Localização com horário, latitude/longitude, precisão e idade da posição; nunca apresentar posição antiga como se fosse atual.
- Até 10 imagens novas elegíveis para sincronização durante o modo de recuperação, priorizando selfies quando a origem puder ser identificada. O Android não oferece garantia universal de distinguir selfies nem permite ligar a câmera secretamente. A implementação deve usar acesso autorizado a mídias/imagens salvas, com transparência e consentimento.
- Upload pendente deve ser retomado quando houver Wi-Fi ou dados móveis. Dados já enviados permanecem na nuvem mesmo após restauração do telefone.

## Controle remoto de aplicativos
- Um app Android comum instalado como aplicativo pessoal não pode desinstalar silenciosamente outros apps nem impedir por conta própria uma restauração de fábrica.
- Remoção remota sem confirmação habitual e restrições à restauração exigem dispositivo previamente provisionado como totalmente gerenciado (Device Owner/Android Enterprise) e políticas compatíveis.
- Essa modalidade precisa ser estudada e testada separadamente; não presumir que estará disponível em qualquer Galaxy ou aparelho pessoal.
- Não tentar contornar proteções do Android, permissões, consentimentos ou segurança de aplicativos bancários.

## Central de emergência bancária
- Não fazer login nos bancos em nome do usuário nem coletar credenciais, tokens ou códigos.
- Oferecer atalhos e instruções oficiais para bloquear cartões, sessões, aparelho confiável e acesso bancário.
- Integração direta só mediante API/parceria oficial do banco; não presumir API pública para bloquear app ou conta.

## Limitações importantes
- Restauração de fábrica normalmente remove o app e dados locais. O que já foi sincronizado com a nuvem permanece.
- O aparelho não transmite enquanto estiver desligado ou sem conectividade.
- GPS desligado, permissões negadas, restrições do fabricante e limites do Android podem impedir novas localizações.
- Não prometer rastreamento invisível, câmera oculta, captura de tentativas de PIN, anti-desinstalação universal ou remoção remota de apps em aparelhos comuns.

## Estado técnico atual — MVP 0.1.0
- Projeto Android Kotlin + Jetpack Compose, package `com.xflux.guardian`, minSdk 26, targetSdk 35.
- Tela inicial com ativação/desativação, solicitação de permissões e histórico local.
- Armazenamento local de até 100 eventos usando SharedPreferences.
- Receiver para mudanças de estado do SIM e receiver de inicialização.
- Foreground service com notificação persistente e registro da última localização conhecida.
- Workflow GitHub Actions para gerar APK debug.

## Próximas etapas técnicas
1. Confirmar build e instalar o APK de teste em aparelho físico.
2. Revisar permissões e comportamento em Android 12–16, especialmente início de foreground service após boot e eventos SIM.
3. Melhorar armazenamento local e exportação de diagnóstico.
4. Projetar backend autenticado, API e banco de dados para sincronização de eventos.
5. Projetar portal web com login, mapa, linha do tempo, dispositivos e ações de emergência.
6. Implementar sincronização de mídia autorizada com limite de 10 imagens e fila offline.
7. Avaliar separadamente o provisionamento Android Enterprise para modalidade avançada.

## Repositório
https://github.com/xfluxsocialclube/XFLUX-Guardian
