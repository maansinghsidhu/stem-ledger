# StemLedger — Bancada de Hastes, Maços e Câmara Fria

**StemLedger** (`com.northfield.stemledger`) é uma bancada de trabalho Android projetada para floristas independentes de casamentos e eventos que funciona 100% offline. Permite criar receitas de arranjos florais em câmaras frias, arredondar totais de hastes para tamanhos reais de maços de atacado (10/12/25/50), acompanhar perdas e excedentes com precisão, separar margens florais e de materiais, e verificar listas de separação direto na tela inicial com um widget Jetpack Glance.

## Principais Recursos
- **Bancada de Receitas em Acordeón:** Bouquets de noiva, centros de mesa e instalações cerimoniais expansíveis com barra flutuante de resumo de maços e câmara.
- **Motor de Maços e Margens de Atacado:** Agrega quantidades de hastes por variedade, adiciona margens de perda configuráveis, arredonda para maços inteiros de atacado e calcula orçamentos de venda ao cliente (`margem floral + margem de materiais + mão de obra + taxa de entrega`).
- **Anel de Excedentes e Tela de Alocação:** Componente interativo Jetpack Compose `Canvas` para visualizar hastes líquidas, margem de perda e excedentes de maços inteiros.
- **Lista de Câmara e Widget Glance:** Organizadas por paleta de cores (`IVORY`, `BLUSH`, `TERRACOTTA`, `EUCALYPTUS`, etc.) com progresso em tempo real na tela inicial.
- **Studio Pro (Google Play Billing v8):** Análise de faturas de atacadistas e painéis de inspiração via Gemini 2.5 Flash com seletor de fotos sem permissões, PDFs profissionais de propostas e câmaras, arquivos ilimitados e sincronização opcional com Google Cloud Firestore.

## Garantia de Privacidade Local-First
Os cálculos de receitas, armazenamento local com Room e SQLite, exportações CSV/JSON e o widget de câmara funcionam 100% offline, sem anúncios e sem cadastros obrigatórios.

## Compilação a partir do Código Fonte
```bash
./gradlew assembleDebug
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```