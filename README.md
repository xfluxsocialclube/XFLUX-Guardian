# XFLUX Guardian

Aplicativo Android nativo de proteção e registro de eventos de segurança, desenvolvido pela XFLUX.

> **Status:** MVP inicial em desenvolvimento. Ainda não é uma solução antirroubo completa nem está pronto para produção.

## O que existe nesta versão

- Interface Android em Kotlin + Jetpack Compose.
- Ativação e desativação da proteção.
- Histórico local dos últimos eventos.
- Registro de alterações observadas no estado do SIM.
- Registro de reinicialização quando o Android entrega o evento.
- Serviço em primeiro plano com notificação persistente.
- Registro da última localização conhecida, incluindo coordenadas, precisão estimada, fonte e horário da leitura quando disponíveis.
- Build de APK de teste pelo GitHub Actions.

## O que está planejado

- Backend e sincronização autenticada com a nuvem.
- Portal web do proprietário com mapa, histórico e dispositivos.
- Fila de envio de registros quando a conexão voltar.
- Sincronização de até 10 imagens novas elegíveis, com permissões e consentimento, priorizando selfies quando a origem puder ser identificada.
- Central de emergência com atalhos e instruções oficiais para proteger contas e bancos.
- Avaliação de gerenciamento Android avançado para ações remotas em dispositivos previamente provisionados.

## Limitações técnicas e de privacidade

- Uma localização registrada pode ser antiga. O app deve mostrar o horário da leitura e a precisão, sem apresentar uma posição anterior como atual.
- GPS, internet, permissões e restrições do fabricante podem impedir novos registros ou transmissões.
- Uma restauração de fábrica normalmente remove o app e os dados locais. Os registros que já chegaram ao servidor permanecem na nuvem.
- Um app pessoal comum não pode desinstalar silenciosamente outros aplicativos, impedir qualquer restauração ou manter rastreamento após a formatação.
- A remoção remota de apps e restrições à restauração exigem gerenciamento especial do Android, configurado previamente e compatível com o aparelho.
- O projeto não usa câmera escondida, não captura PINs e não tenta contornar a segurança de aplicativos bancários.

## Compilar

O workflow **Android APK** executa `gradle assembleDebug` com JDK 17 e publica o artefato `XFLUX-Guardian-Test-1`.

1. Abra a aba **Actions** deste repositório.
2. Selecione a execução mais recente de **Android APK**.
3. Quando terminar com sucesso, baixe o artefato `XFLUX-Guardian-Test-1`.
4. Extraia o ZIP e instale o APK de teste em um aparelho Android compatível.

O APK debug é para testes e não é uma versão assinada para publicação na Google Play.

## Documentação

- [Plano do projeto e decisões](docs/PLANO_DO_PROJETO.md)
- [Arquitetura da nuvem e sincronização](docs/NUVEM_E_SINCRONIZACAO.md)
- [Migração SQL Supabase com políticas de segurança](supabase/migrations/202612120001_guardian_cloud.sql)
- [Repositório XFLUX Guardian](https://github.com/xfluxsocialclube/XFLUX-Guardian)

## Identificação

**Marca:** XFLUX  
**Aplicativo:** XFLUX Guardian  
**Pacote Android:** `com.xflux.guardian`
