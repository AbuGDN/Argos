# CLAUDE.md — contexto do projeto Argos (antigo WID)

Leia o `README.md` para a visão geral e o setup. Este arquivo guarda o que um assistente precisa saber
para continuar o trabalho sem redescobrir tudo.

## Identidade

- Nome **Argos** (o gigante de cem olhos), slogan "Cem olhos sobre a guerra". Visual "conspiracionista":
  logo = olho no triângulo (Olho da Providência), paleta roxa em `ui/Theme.kt` (desde a 1.0.49;
  antes preto e ouro): preto `#07060A`, `Accent #9479EA` (texto e ícones), `AccentDeep #4B2FA0` (fundos), claro
  `#E7E3F0`, cinza `#8A86A0`, fúcsia `Alert #D6337F` **só** para alertas. O dono não quer vermelho nem dourado.
  Exceção: níveis de desastre do GDACS, em vermelho/laranja/verde por serem nomes oficiais. Títulos em Plus Jakarta
  Sans. Tema escuro (vidro) é o padrão; AMOLED é preto puro e o claro, lavanda. O painel web, a página de download
  e o carrossel continuam em preto e ouro.
- O pacote `com.abugdn.wid`, a pasta `backend/wid` e `WID_VERSION_CODE` ficam com o nome antigo de
  propósito (mudar o applicationId quebraria as atualizações).
- O repositório foi renomeado para **`AbuGDN/Argos`** (26/09/2026). App e página ainda têm `AbuGDN/WID`
  como segunda opção (o GitHub redireciona o nome antigo); pode ficar.
- Página de download: **https://abugdn.github.io/Argos/** (GitHub Pages da branch `gh-pages`).

## Onde estamos (22/12/2026)

- App na **versão 1.0.49** (versionCode = run_number do workflow "App Android"; a próxima entrada do
  CHANGELOG é **50**). Branch padrão/base: `claude/adoring-hamilton-kr5stn` (ainda não virou `main`).
- Fluxo usado nas sessões em nuvem: trabalho na branch `claude/app-information-suggestions-8g3ca9`
  (recriada a partir da base a cada rodada) → PR para a base → build "App Android" verde → merge com
  **`[skip ci]` no título do merge** (senão o merge gera uma segunda release igual). Mudanças só em
  `backend/`/`web/` não compilam app: merge direto. No PC, commitar direto na base também funciona:
  todo push que mexe em `android/` publica release.
- Últimas versões: 38–41 (sirenes Tzeva Adom, sismos, alertas de viagem, ultimatos, curso rápido,
  regras de alerta, busca com filtros, compartilhar para o Argos, comparar, status das fontes, quem apoia
  quem, termômetro diplomático, "E o Brasil?", contagem de uso GoatCounter); 42 (placar aéreo da Ucrânia,
  Conselho de Segurança, tempo, temas, modo manchetes, widgets de prazo e sirenes, boletim mensal);
  43 (correção: crash ao rolar Ferramentas, chave repetida `radar:2`); 44 (fome/IPC, deslocados/ACNUR,
  imprensa/CPJ, gás na Europa, busca de sanções, quem arma quem, bases no mapa, verificar imagem,
  antes e depois por satélite); 45 (feito no PC: atenção do mundo e guerras esquecidas — Wikipédia +
  UCDP —, gastos militares/SIPRI, arsenais nucleares/FAS, "quem sancionou" que vinha vazio; e visual: mapa
  escuro da Esri com nomes em inglês, ícones no lugar de emojis, Radar com 4 abas, Ferramentas com busca/
  mais usadas/grupos recolhíveis, temas num botão da tela Hoje, carregamento sozinho na 1ª abertura);
  46 (nomes e siglas na tradução, fotos maiores); 47 (rework visual do mapa: ícones de avião no rumo,
  porta-aviões, navios dos estreitos, sismos, escudos das bases, legenda e balão escuro); 48 (desastres no
  mundo pelo GDACS: cartão no Radar, camada do mapa, aviso de alerta vermelho — 1º assunto fora de guerra); 49 (visual novo:
  roxo e vidro, fontes embutidas, ícones Phosphor duotone, mapa em tela cheia).
- Pendências para o dono decidir: o cartão da imprensa (CPJ parado, ver abaixo) e atualizar `Arms.kt` para
  o SIPRI 2021–25. Features recusadas por falta de fonte (ver lista abaixo): mapa de eventos (ACLED/GDELT),
  NOTAMs, ciberataques (CFR parado em 2023), votos da Assembleia Geral (só placar, não provado).
- Conferido em 30/09/2026 (no PC, com internet):
  - `data/Arms.kt`: os 30 números batem com as tabelas 1 e 2 do fact sheet do SIPRI de mar/2025
    (2020–24). **Já existe o de mar/2026 (2021–25)**: `sipri.org/sites/default/files/2026-03/fs_2603_at_2025.pdf`.
    Nele a fatia russa na Índia **sobe** (36 → 40%): a nota "a fatia russa caiu" deixaria de valer.
  - Radar: refugees, hunger e gas com dados coerentes. **sanctionlist** tinha "quem sancionou" vazio em
    todas as linhas (corrigido no `ad4a331`). **press**: a base pública do CPJ não recebe mortos desde
    15/01/2025 (2023: 103, 2024: 124, 2025: 7, 2026: 0); o código consulta certo, a fonte parou. O cartão
    mostra "0 neste ano" como se fosse dado real — decisão pendente do dono.
  - Fontes para features novas, medidas do PC e do GitHub (Diagnóstico de fontes, run 36798568135):
    ✅ Wikimedia pageviews (GitHub ok, CORS *); ✅ SIPRI milex `SIPRI-Milex-data-1949-2025_v1.2.xlsx`
    (fixo); ✅ FAS "Status of World Nuclear Forces" (início de 2026, fixo); ✅ UCDP downloads públicos
    (`ucdp-brd-conf-261-csv.zip`, mortes em combate até 2025; a API pede token). ⚠️ CFR Cyber Operations:
    CSV público ok no GitHub, mas o registro mais novo é de 19/12/2023. ⚠️ Assembleia Geral: listagem do
    press.un.org ok no GitHub, a página do comunicado dá desafio anti-robô (3 KB); placar só pelo RSS
    (não provado: nenhum item de votação no RSS no dia do teste); digitallibrary.un.org bloqueia tudo (202
    vazio). ❌ GDELT: 429 a partir do GitHub (GEO 2.0 dá 404). ❌ ACLED (403) e API da UCDP (401) pedem
    cadastro/chave. ❌ NOTAM da FAA: 403 (Akamai); a API oficial pede cadastro.
- Fora do app: `web/carrossel/` (slides do Instagram, só para o dono) e um vídeo de apresentação de 30 s
  (vertical, feito com a skill "motion-graphics-video" do próprio dono; o vídeo e o código dele não
  estão no repositório).

## O projeto em uma frase

App Android pessoal de notícias de guerra (foco Israel/Oriente Médio, depois EUA e o mundo), em
português, para o dono e até 4 amigos, com **custo zero**: backend em Python rodando no GitHub Actions
que publica JSON na branch `gh-pages`; app Kotlin/Compose que lê esse JSON.

## Como o dono trabalha

- Conversa em **português**; textos de UI, notas de versão, commits e comentários em português.
- Ciclo típico: pede ideias → escolhe quais ("todas menos X") → tudo entra numa atualização. Para cada
  atualização do app: implementar, acrescentar entrada no `CHANGELOG` (`data/WhatsNew.kt`), push,
  conferir o build no Actions, responder com um resumo curto do que entrou.
- Descartou até agora: ler em voz alta (TTS), grupo/bot no Telegram ou Discord, PWA/app web, tradução
  ou textos com LLM/IA, mapa colorido por tendência, "baixar tudo offline", backup/exportação, mapa em
  time-lapse/replay, modo "sala de situação"/Modo Evento/TV, sons, quiz, podcasts/vídeos no app, QR
  "continuar no PC", luzes da noite por satélite no app, igualar o painel web ao app, "dieta de notícias"
  (tempo de leitura/pausas). Não re-sugerir.
- **Tradução com modelo de IA no servidor: testada e descartada (01/10/2026).** O dono perguntou e pediu
  o teste; NLLB-200 distilled 600M (Meta) em 35 manchetes reais: inglês bem melhor que o ML Kit ("Renee
  Good", "ICE" certos), mas corta a 2ª frase e erra sentidos ("midair stabbing" -> "ataque aéreo");
  hebraico e árabe ruins ("סוכל" -> "focado", "مسيرة" drone -> "manifestação"); 9 s por texto num Ryzen
  5 2600 (6 núcleos), o Actions tem 4. Decisão do dono: "deixar quieto". Não re-sugerir; Hugging Face
  Spaces também descartado (dorme, lento em CPU).
- Pediu sugestões de **features novas**, não complementos de coisas que já existem.
- Autorizou sem perguntar: abrir PR, conferir o build e fazer o merge. Teste de fumaça só em mudança
  grande de UI (não rodar em correção pequena).
- Restrições firmes: custo zero, só Android, repo público.

## Mapa do código

```
backend/                 Python 3.11 (feedparser, httpx, PyYAML). Rodar: python -m wid.build --out ../site
  config/sources.yaml    ~33 veículos: url (ou lista de alternativas), lang pt|en|he|ar, origin, weight
  config/keywords.yaml   termos de guerra, tags de região, topics (temas: nuclear, drones... → cluster.topics), boost, termos de urgência; standalone_tags (ICE entra
                         sem termo de guerra) e weak_tags (Brasil não conta como região no filtro); nenhuma das
                         duas entra no Relógio; "!TERMO" diferencia maiúsculas (ICE ≠ ice)
  wid/fetch.py           download/parse RSS, canonical_url, limpeza de resumos, Google News
  wid/text.py            tokens() com dicionário PT→EN (CANON/PHRASES) e hebraico/árabe→EN (CANON_RTL,
                         prefixos colados, normalize_rtl) para agrupar entre idiomas
  wid/keywords.py        Match: relevante se ≥1 termo de guerra e (região ou ≥2 termos)
  wid/cluster.py         agrupamento guloso por sobreposição de tokens (janela 18 h), scores, lead()
  wid/analysis.py        figuras (mortos/feridos), enquadramento, lados ("opostos"/"um_lado"),
                         violação de trégua, tensão/anomalia, sagas, first.json
  config/radar.yaml      Radar: países/zonas/fontes de cada seção e intervalo mínimo entre coletas
  wid/radar.py           Radar (radar.json): IODA, OpenSky, NASA FIRMS, PortWatch, cotações (Stooq →
                         Yahoo → câmbio aberto), Tech for Palestine + HDX HAPI, perdas (russianwarship.rip),
                         RSS oficiais/sanções/análises/checagens, CrisisWatch, Polymarket, aviões
                         militares (adsb.lol), porta-aviões (USNI Fleet Tracker), frente (DeepStateMap), sirenes
                         (Tzeva Adom; oref.org.il dá 403 no GitHub; dicionário de cidades em sirens_cities.json),
                         sismos (USGS), desastres (GDACS: SEARCH com datas, URL montada à mão por causa do ";"),
                         alertas de viagem (Departamento de Estado dos EUA), Conselho de Segurança
                         (press.un.org + Security Council Report: reuniões, aprovadas, vetos) e tempo (Open-Meteo,
                         com poeira do serviço de qualidade do ar), deslocados (ACNUR, anual), fome e preços
                         (IPC/HDX HAPI), gás na Europa (AGSI+ sem chave, ENTSOG/TurkStream), jornalistas mortos (CPJ) e
                         lista de sanções (OpenSanctions → sanctions.tsv.gz à parte, baixada pelo app só na busca). Cada seção é
                         independente e guarda o último dado bom; baselines em stats/radar_state.json.
                         apply_signals() soma apagão/espaço aéreo fechado na tensão (parts.sensores);
                         correlate() junta sinais de tipos diferentes na mesma região (radar.incidents); link_factchecks()
  wid/build.py           orquestra; escreve feed.json (com "global" = Relógio do Argos), top.json,
                         history/, stats/daily.json (com pico de tensão do dia), sagas.json;
                         merge() guarda manchetes trocadas em article.edits
  wid/trust.py           por história: wires (árvore de fontes: agências citadas no título/resumo, com maiúsculas),
                         confidence (alta/media/baixa/conflito + motivos) e spread (1ª aparição por origem)
  wid/diplomacy.py       termômetro diplomático: categorias por regex no título (pt/en), 7 dias → diplomacy.json
  wid/airwar.py          placar aéreo da Ucrânia (drones/mísseis/abatidos por noite, regex nas manchetes) → airwar.json
  wid/radar.py → attention  Atenção do mundo: visitas diárias da Wikipédia (API de pageviews, sem chave) por
                         guerra, somando 8 idiomas; títulos em inglês em radar.yaml → attention.conflicts, os
                         outros idiomas vêm dos links entre idiomas (segue redirecionamento: pageviews conta só o
                         título exato). Cada guerra tem também os conflict_id do UCDP (`ucdp:`)
  tools/gerar_dados_fixos.py  gera WarDeaths.kt (UCDP), MilitarySpending.kt (SIPRI) e NuclearForces.kt (FAS) das
                         fontes originais, com o sha256 do arquivo no cabeçalho. Roda no PC (openpyxl em
                         tools/requirements.txt, fora do CI). Não edite esses .kt à mão
  wid/deadlines.py       ultimatos ("48 horas para…") nas manchetes → deadlines.json, com "o que aconteceu depois"
  tests/                 pytest com fixtures; rode sempre antes do push
android/app/src/main/java/com/abugdn/wid/
  WidApp.kt              Application: Repository, canais, agenda workers
  data/Models.kt         espelho do feed.json (kotlinx.serialization, ignoreUnknownKeys) + TAG_LABELS
  data/Repository.kt     refresh (baixa + traduz), fullText (Readability4J + ML Kit), salvos, lidas,
                         snapshots, arquivo, stats, first, changelog; applySourcePrefs (veículos)
  data/Settings.kt       SettingsStore em SharedPreferences ("s_*"); normalize(); detecção de sensível
  data/Updater.kt        consulta Releases do GitHub, baixa APK via DownloadManager
  data/Context.kt        textos fixos: ACTORS, PEOPLE, GLOSSARY, REGION_CONTEXT, SOURCE_PROFILES
  data/Milestones.kt, Conflicts.kt, WhatsNew.kt (CHANGELOG por versionCode)
  data/Translator.kt     ML Kit en/he/ar→pt; idioma detectado pelo alfabeto; um modelo por idioma
  data/NameGuard.kt      protege nomes de pessoas e siglas do ML Kit (marcadores ZQXA…)
  data/Vigil.kt          registro de vigília (alertas com data/hora, vigil.json); Bulletin.kt: boletim semanal
  data/Ranges.kt         alcance de mísseis/defesas desenhado no mapa; Weapons.kt: fichas das armas
  data/Cities.kt         cidades para o mapa "por cidade"; Truces.kt: contador de tréguas
  data/Quotes.kt         "quem disse o quê" (aspas + verbo de fala + uma pessoa-chave, quotes.json)
  data/Personal.kt       Dossiês (assunto + termos → linha do tempo automática) e Minhas previsões
  ui/PersonalScreens.kt  sub-abas Dossiês e Previsões da aba Salvos; ui/Watch.kt: olho animado e ticker
  data/Radar.kt          espelho do radar.json (+ military, carriers, frontline; polígonos em frontline.json); Agenda.kt (agenda, "neste dia", relógios das capitais,
                         nascer/pôr do sol); Power.kt (quem manda em cada lado, linha do tempo dos reféns)
  data/RadarChanges.kt   "o que mudou desde a última visita" no Radar (retrato salvo ao sair da aba)
  data/Alerts.kt         sirenes (ao vivo: parseLiveSirens), sismos, alertas de viagem, ultimatos (Deadline)
  data/Usage.kt          contagem anônima de uso (GoatCounter /count, 1×/dia, user-agent de navegador; desligável
                         em Ajustes → Privacidade). O código da conta fica em web/app-config.json (vai para o site;
                         vazio = não conta). Painel e página de download contam com o mesmo código
  data/Attention.kt      espelho de radar.json → attention e forgottenRows() (parte nas mortes × parte na atenção);
                         ui/WarDataScreens.kt: Atenção do mundo (rota "attention:0"), Guerras esquecidas
                         ("attention:1"), Gastos militares ("milex") e Arsenais nucleares ("nuclear")
  ui/MapMarkers.kt       ícones do mapa desenhados no aparelho (MapGlyphs, com cache): avião virado para o rumo
                         (silhueta ✈ dos Material Symbols via PathParser), porta-aviões, navio dos estreitos
                         (STRAIT_POINTS), escudo das bases, sismo, alfinete de cidade, disco da região com anel
                         da tensão. Legenda (MapLegend) no MapScreen. O balão branco do osmdroid é trocado por
                         res/layout/bonuspack_bubble.xml do app (mesmo nome vence o da biblioteca; mantenha os ids)
  ui/MapTiles.kt         fundo do mapa: Esri World_Dark_Gray_Base + camada de nomes World_Dark_Gray_Reference
                         (mesmos do painel web, sem chave) e satélite; `MapView.useArgosTiles()`. Crédito da Esri
                         visível (DARK_MAP_CREDIT). Não volte ao MAPNIK: claro e com nomes na língua local
                         Desde a 1.0.49 o cinza é tingido de roxo-noite no aparelho (paletteTint,
                         ColorMatrix no TilesOverlay e na camada de nomes; satélite fica natural). O MapScreen virou
                         tela cheia: pílula do título, botões de vidro (Tendência, camadas ≡ num FlowRow), legenda e
                         a lista numa gaveta (BottomSheetScaffold dentro de um Box com clipToBounds: sem ele a gaveta
                         recolhida desenhava a lista por baixo da barra de abas). Regiões: ponto com halo na cor da
                         tensão (MapGlyphs.region + regionAnchorV), nome só nas 5 maiores e não colado noutra com nome
  ui/ArgosIcons.kt       emoji no começo de título de cartão (ArgosCard), botão, chip ou ferramenta vira ícone
                         (IconText/emojiIcon); desenhos em ArgosIconPaths.kt, GERADO por
                         backend/tools/gerar_icones.py (Phosphor Icons 2.1.1 duotone, MIT, desde 21/12/2026;
                         antes Material Symbols). Ícones da interface (barras, voltar, ⓘ, setas)
                         no objeto Ph; as silhuetas de avião, navio e chama do mapa ficaram fixas em MapMarkers.kt. Emoji novo como ícone:
                         acrescente no gerador; sem desenho ele continua como emoji. O teste IconsAndRoutesTest
                         falha se uma ferramenta ficar sem ícone (bandeiras ficam como emoji de propósito)
  data/Course.kt         Curso rápido (lições); ui/CourseScreen.kt
  data/WorldData.kt      espelho de refugees/hunger/gas/press/sanctionlist do radar.json; ui/WorldDataCards.kt: cartões
                         (Números: fome, deslocados, imprensa; Mercados: gás). data/Arms.kt (SIPRI 2020–24, fixo) e
                         data/Bases.kt (bases estrangeiras, camada "Bases" do mapa). ui/WorldScreens.kt: Quem está
                         sancionado?, Quem arma quem, Verificar imagem (compartilhar foto → busca reversa + EXIF) e
                         Antes e depois por satélite (WMS da NASA GIBS: HLS 30 m e VIIRS)
  ui/AlertScreens.kt     telas Sirenes (consulta a cada 5 s só com o app na frente) e Ultimatos; ui/AlertCards.kt:
                         cartões do Radar (sirenes, sismógrafo, viagem) e LocalGo (abre rotas de qualquer tela)
  ui/Trust.kt            ConfidenceCard (+ árvore de fontes), SpreadCard, TensionBreakdown (regions.parts/why),
                         SinceLastVisitCard (visita gravada em prefs "visit_<tag>"), IncidentsCard
  ui/MethodScreens.kt    Contradições ao vivo e "Como sabemos?" (metodologia: mudou uma regra, atualize o texto)
  data/Rules.kt          regras de alerta da pessoa (tensão, Radar em alerta, mercado, palavra; avisa na virada),
                         radarAlertTags(); ui/RulesScreen.kt. data/Alliances.kt: "quem apoia quem" (fixo até 2025)
  ui/WorldCards.kt       cartões ONU, tempo, placar aéreo e sirenes por hora; ui/MonthlyBulletin.kt: boletim mensal
  widget/AlertWidgets.kt widgets Próximo prazo e Sirenes (Glance)
  ui/ExtraScreens.kt     TopicScreen (tema), Comparar (regiões/datas), Status das fontes, Quem apoia quem (grafo em Canvas),
                         Termômetro diplomático (+ DiplomacyCard) e BrazilImpactCard ("E o Brasil?")
  ui/HomeScreen.kt       search()/parseSearch(): filtros região:, fonte:, lado:, antes:, depois:, tipo:
  Compartilhar           intent SEND text/plain → Repository.findShared (link, depois palavras do título/og:title)
  ui/ScaleScreen.kt      "E se fosse no Brasil?"; ui/SmallMap.kt: mapa osmdroid com as proteções do MapScreen
  ui/RadarScreen.kt      aba Radar: Sensores, Mercados, Números (+ Contexto no fim), Vozes (+ Análise no fim);
                         rotas antigas "radar:4"/"radar:5" passam por radarTabFor(); em Sensores os
                         cartões em alerta sobem e os calmos vêm recolhidos
  ui/Sala.kt             visual "sala de situação + vidro" (1.0.49, 21/12/2026): CardShape (cantos 20 dp), salaFrame (moldura de 1 px), salaLabel (rótulo
                         espaçado), utcNow(); glass(state) = vidro com borrão (biblioteca Haze 1.1.1: as 1.5+
                         puxam Compose mais novo que o BOM). Vidro só onde há imagem atrás: camadas e legenda
                         do mapa (o MapView do osmdroid é borrado de verdade no Android 12+) e manchete da
                         Principal do dia sobre a foto. No tema, labelMedium e salaLabel são Plus Jakarta em
                         maiúsculas espaçadas (eram mono até 21/12/2026); labelSmall fica em Inter. Na mesma prévia: paleta roxa (Accent #9479EA texto, AccentDeep #4B2FA0
                         fundos, Alert fúcsia #D6337F, tensão ardósia→roxo→orquídea→fúcsia), fundo ArgosBackdrop
                         (camada própria: redesenhar a cada quadro travava), cartões translúcidos de 20 dp, barra de
                         baixo em pílula, fontes embutidas em res/font (Plus Jakarta Sans em títulos, rótulos e números; Inter no texto; Cinzel na marca;
                         Source Serif 4 só no modo de leitura com serifa; JetBrains Mono descartada pelo dono;
                         OFL em android/licencas-fontes). Medido no emulador com GPU (22/12/2026, contra a
                         1.0.48): 27 ms por quadro parado (era 21) e 25-28 rolando (era 16-23), engasgos na mesma faixa. Borrão de
                         verdade no mapa, na Principal do dia e na barra de baixo. Ícones de cartão em pastilha de vidro (GlassIcon); conjunto de ícones: Phosphor Duotone (escolha do dono)
  ui/GlassButtons.kt     GlassChip, GlassButton (primary = ação principal) e GlassIconButton: botões de vidro com volume
                         (Modifier.glassVolume: luz no alto, sombra embaixo) que afundam ao toque. Todo botão novo usa
                         estes, não os do Material; em AMOLED e claro eles caem no componente comum. As abas (menos o
                         Mapa) passam por trás da barra de baixo: a lista soma LocalBarInset ao espaço do fim
  res/font               um arquivo por peso, gerado por backend/tools/gerar_fontes.py. Não volte a arquivo variável:
                         dependendo da ordem da tela, a Plus Jakarta saía sem o peso (títulos finos)
  ui/Cards.kt            ArgosCard: cartão padrão (título, "fonte · atualizado há X", ⓘ com a explicação,
                         recolhível). Cartão novo usa ele; texto longo de fonte vai no `info`, não no corpo
  ui/Tools.kt            Ferramentas (TOOL_GROUPS) e painel da tela Hoje. Navegação por rotas em
                         MainActivity.go(): "clock", "radar:N", "map:trend", "library:N", "region:TAG"...
                         (mesmos nomes dos atalhos do ícone/notificações)
  ui/SavedScreen.kt      aba Biblioteca: Salvos, Dossiês, Previsões, Arquivo (ArchiveScreen.kt), Lidas
  sync/                  SyncWorker (30 min), DigestWorker, Notifier, NotificationActionReceiver
  ui/                    Compose; MainActivity faz a navegação por estado (sem navigation-compose)
  widget/                Glance: TopWidget, CompactWidget, RegionWidget (+ configuração), ClockWidget
web/                     página de download (index.html, icon.svg), status.html (fontes e sensores),
                         carrossel/ (ferramenta pessoal do dono, sem link em lugar nenhum e noindex: escolhe uma
                         história do feed.json e gera 4 slides 1080×1350 editáveis em Canvas para o Instagram
                         (notícia, o que aconteceu, "siga para mais" com texto salvo no navegador, fontes; o dono
                         pediu curto: não voltar a pôr números/lados/contexto/mapa); *asteriscos* = destaque dourado
                         (layout()/fitText), selo da capa, frase-chave, textura, barra de progresso, botão Legenda;
                         imagens: Wikimedia Commons (API com origin=*, crédito e licença desenhados), arquivo do
                         aparelho ou foto da notícia só se o site mandar CORS (senão o canvas não exporta); tradução pelo Translator do Chrome com o cache do painel); build.py copia para a gh-pages →
                         GitHub Pages em abugdn.github.io/Argos/. Busca o APK mais novo pela API
  painel/                painel para PC (abugdn.github.io/Argos/painel/): globo 3D (MapLibre 5, em
                         vendor/, sem CDN) com regiões/tensão, cidades, focos, aviões, porta-aviões,
                         frente e alcances; lê os mesmos JSON do app. Tradução pela API Translator do
                         Chrome (no computador). geo.json é gerado por backend/wid/webgeo.py a partir dos
                         arquivos Kotlin do app (Models, Cities, Ranges, Context, Milestones, Conflicts,
                         Images, MapScreen.REGION_POINTS, Agenda.CAPITALS, Power): região nova no app (TAG_LABELS,
                         REGION_POINTS, REGION_FLAGS, REGION_CONTEXT) aparece no painel; o mapa país→região é
                         COUNTRY_TAG em features.js. Mudou esses dados no
                         app, o site acompanha. app.js = globo, painéis, busca; features.js = dia/noite,
                         arcos entre regiões, estreitos, ficha do país (Wikidata/Wikipédia no navegador),
                         comparar, arquivo, atalhos, mercados e imagem para compartilhar. Marcadores HTML
                         atrás do globo são escondidos à mão (hideBackside), o MapLibre só os esmaece.
                         detail.js = detalhe grátis e sem chave: relevo 3D (AWS terrarium), prédios/ruas/
                         nomes (OpenFreeMap), nuvens (EUMETSAT WMS, 15 min), luzes das cidades só na noite
                         (lights.geojson + filtro "within"), fundo "NASA de ontem" (GIBS); "Alta qualidade"
                         liga relevo+prédios, de fábrica só em PC forte. Cidades 3D realistas (Google/Cesium)
                         exigem chave: não usar.
                         motion.js = animações (abertura, flyCam com inclinação, varredura, ping de notícia
                         nova, arcos que se desenham, contorno do país sob o mouse, contagens, cascata,
                         fogo, frente, alvorada, retícula, urgente datilografado); envolve funções de
                         app.js/features.js reatribuindo o nome global (load = ..., showDetail = ...).
                         Voo de câmera: use flyCam(), não map.flyTo
.github/workflows/
  update-feed.yml        coleta; ciclos de ~5 h (11 rodadas × 30 min); cada rodada pega o backend novo
  build-android.yml      compila e publica release v1.0.<run_number> a cada push em android/
```

## Armadilhas conhecidas (já custaram builds)

- **Não havia Android SDK na sessão em nuvem**: o app só era compilado no CI. No PC dá para compilar
  localmente (`cd android && ./gradlew assembleDebug`); ainda assim confira o Actions depois do push.
- **No PC Windows** (desde 30/09/2026: Python 3.11, Temurin 17, Android Studio + SDK 35): o Windows
  não tem o banco de fusos do `zoneinfo`, e `ZoneInfo("America/Sao_Paulo")` em `wid/build.py` derrubava
  os testes. O `requirements.txt` instala `tzdata` só no Windows. O Gradle acha o SDK pelo
  `android/local.properties` (`sdk.dir=...`), que é da máquina e fica fora do git.
- **Sessão em nuvem sem acesso à maioria dos sites** (o proxy recusa): para saber se uma fonte funciona,
  use o workflow "Diagnóstico de fontes" (edite `.github/diagnose/urls.txt` e dê push; o log mostra
  código HTTP, CORS e trechos). No PC com internet dá para testar direto com curl.
- **Aspas dentro de strings Kotlin**: `"texto "entre aspas""` quebra o build. Use `\"` ou aspas
  tipográficas “ ”.
- **Compose × Glance**: `Text`, `padding`, `fillMaxSize`… existem nos dois. Não misture imports dos dois
  no mesmo arquivo (por isso `RegionWidgetConfigActivity.kt` é separado de `RegionWidget.kt`).
- **Lambda final**: em composables com `onDismiss` etc., o parâmetro de função precisa ser o último
  para aceitar `{ }` fora dos parênteses.
- **osmdroid se destrói ao sair da tela** (`destroyMode` padrão): o `MapView` guardado no `remember`
  voltava quebrado e criar `Polygon`/`Marker` nele derrubava o app. Fica `setDestroyMode(false)` e o
  `onDetach()` só no `DisposableEffect`; o `update` do mapa roda dentro de `runCatching`.
- **osmdroid (mapa)** desenha fora dos próprios limites; o `MapView` fica dentro de um `FrameLayout`
  com `clipChildren` + `Modifier.clipToBounds()`. Não remova.
- **versionCode = run_number do workflow "App Android"**. A entrada nova do `CHANGELOG` usa o número
  esperado (última execução + 1). Build local sem `WID_VERSION_CODE` sai como 1.
- **Cron do GitHub é pouco confiável** (rodava a cada ~6 h). O ciclo longo em `update-feed.yml` resolve;
  se mudar o backend, o ciclo em andamento pega o código novo na rodada seguinte.
- **Times of Israel** bloqueia os IPs do GitHub (403); cai para Google News (links de redirecionamento,
  sem resumo). `lead()` evita usar esses links como título do grupo.
- **Tradução**: `data/TranslationGlossary.kt` corrige o ML Kit (pré: siglas/termos ambíguos em inglês
  viram a forma por extenso; pós: pt-PT→pt-BR, termos militares, nomes em inglês, concordância com
  "Estados Unidos"). Testes em `android/app/src/test/` (rodam no CI). Ao mudar regras, aumente
  `VERSION` — o app descarta e refaz as traduções guardadas.
- **Nomes e siglas na tradução** (`data/NameGuard.kt`, 1.0.46): no inglês, entre o glossário e o ML Kit,
  nomes de pessoas e siglas viram marcadores `ZQXA`…`ZQXH` e voltam depois (a volta ignora a caixa: o
  ML Kit às vezes devolve "zqxa"). Nomes aprendidos dos textos do lote (2+ palavras com maiúscula no
  meio de frase normal), **só os que têm palavra comum do inglês** ("Renee Good", "Condoleezza Rice");
  siglas de 2 a 4 letras, menos as que o tradutor já acerta (`KNOWN_ACRONYMS`: BBC, CIA, FBI, RAF…);
  "Trump" sempre (`ALWAYS`: saía "trunfats"). Falso positivo novo ("Most Americans") vai para
  `NOT_PERSON`; confira rodando `learn()` sobre o feed.json da gh-pages. Medido
  no emulador em 01/10/2026: proteger o que já saía certo piorava ("diz ao BBC"); sobrenome inventado
  como marcador bagunçava frases; pôr a manchete em minúsculas não muda nada no ML Kit. Hebraico e árabe
  não passam por ele. Para medir o ML Kit de novo: `ProbeTest` instrumentado numa branch de teste com o
  `smoke.yml` trocado por `connectedDebugAndroidTest`. Pronto na branch `teste-nomes-mlkit` (mantida de
  propósito): edite `ProbeTest.kt` lá, commit `[skip ci]` no topo, dispare "Teste de fumaça" nela e
  baixe o artefato "probe".
- **Radar**: do GitHub, Yahoo dá 429, Stooq pede JavaScript, FRED não responde (Brent vem da tabela do
  EIA) e crisisgroup.org dá 403 (CrisisWatch vem da cópia do Internet Archive). Para testar uma fonte
  nova a partir dos servidores do GitHub: `.github/diagnose/urls.txt` + workflow "Diagnóstico de fontes". Focos de calor precisam do secret `FIRMS_MAP_KEY`; OpenSky aceita
  `OPENSKY_CLIENT_ID/SECRET` opcionais. A cobertura do OpenSky no Oriente Médio é pequena (poucos aviões
  visíveis); por isso o status só sai depois de 3 dias de linha de base.
- **Regex em loop trava o app**: nunca compile `Regex(...)` dentro de funções chamadas por notícia
  (cartão de pessoa travava assim). Use `wordRegex()` (Settings.kt, com cache) e tire buscas no feed
  inteiro da thread principal (`produceState` + `Dispatchers.Default`).
- **Fotos das notícias** (backend, `wid/fetch.py`): `better_image()` conserta o endereço (BBC 240→976,
  CNN Brasil w=200→976, Ynet _medium→_x-large, NPR original→1200, Estadão `&amp;`; Walla dá 403 e vira sem
  foto) e `upgrade_images()` busca na página da notícia a foto que faltou (og:image) ou a versão grande do
  Guardian (srcset; a URL dele é assinada e o og:image tem o selo do jornal). Até 40 páginas por rodada;
  as já tentadas ficam 3 dias em `stats/image_checked.json`. Link do Google News (Times of Israel, Haaretz,
  Al Arabiya) e Washington Post não têm foto. Medido em 01/10/2026 baixando as fotos de cada fonte.
- **Fotos**: `WIKI_TITLES`/`REGION_FLAGS` em `data/Images.kt`; Wikimedia exige o user-agent do Coil
  configurado em `WidApp.newImageLoader()`. **Cabeçalhos HTTP só em ASCII**: um acento no User-Agent
  fez o OkHttp derrubar o app a cada foto (há teste).
- **Teste de fumaça** (`.github/workflows/smoke.yml` + `.github/smoke/`): emulador no Actions que navega
  pelo app e falha se houver crash. Rode (Actions → Teste de fumaça → Run workflow) antes de publicar
  mudanças grandes de UI. Crashes no celular aparecem na próxima abertura (`CrashLog`).
- **Chave de LazyColumn única**: várias ferramentas levam à mesma rota (ex.: radar:2); a lista usa rota + nome.
  Chave repetida derruba o app ao rolar (crash da 1.0.42). Na dúvida, não use chave.
- Extração de números: idades ("14-year-old"), anos e porcentagens não são vítimas (há teste).
- **Tela Hoje configurável**: blocos em `HOME_BLOCKS`/`PANEL_ITEMS` (Settings.kt), ordem e ocultos salvos
  em `s_home_order`/`s_home_hidden`/`s_panel_*`. Bloco novo: acrescente no mapa (entra no fim da ordem de
  quem já tinha configurado) e trate o id em `HomeScreen`/`HomePanel`.
- **Painel web**: teste local servindo uma cópia da gh-pages + `copy_web()` com `python -m http.server`
  e Playwright (Chromium com `--use-angle=swiftshader` para o WebGL). Os blocos de mapa (Esri; o CARTO passou a exigir chave e mostra "API KEY REQUIRED")
  não carregam na sessão em nuvem; o fundo vetorial (countries.geojson) aparece mesmo assim.
- **SIPRI recusa conexões às vezes** (01/10/2026: TLS cortado no site inteiro, do Python e do curl, enquanto
  UCDP e Google respondiam; na véspera o curl baixava). O gerador aceita o arquivo baixado pelo navegador:
  `tools/gerar_dados_fixos.py --milex arquivo.xlsx` (também `--ucdp`, `--fas`).
- **Artefato do teste de fumaça na sessão em nuvem**: o link de download (blob.core.windows.net) é recusado pelo
  proxy; dá para ler o log do job (crashes e "processo vivo?" no fim), mas as capturas só no navegador/PC.
- **Emulador do teste de fumaça tem 320×640**: coordenada fixa (y=1500) cai fora da tela e o passo "passa"
  sem fazer nada. run.sh usa W/H de `wm size` (swipeup, tap relativo) e `tool "busca" "Nome"` para abrir
  ferramenta pela busca. Até 01/10/2026 o roteiro saía do app no passo 15 e as telas seguintes não eram
  testadas; verde do workflow não prova tela: confira as capturas (artefato "smoke").
- **Prévia no PC**: build debug = "Argos prévia" (`com.abugdn.wid.previa`), instala ao
  lado do app real; `gradlew assembleDebug -Pemulador` inclui x86_64. Ferramentas e emulador desta máquina: capítulo
  `docs/modulos/argos.md` do ClaudeV3.
- **Teste de fumaça sem publicar**: push que mexe em `android/` publica release em QUALQUER branch. Para testar
  antes, mande para uma branch de teste com um commit vazio `[skip ci]` no topo (nenhum workflow de push
  roda), dispare "Teste de fumaça" nessa branch e só depois mande o commit real para a base.
- Textos de contexto/pessoas/marcos vão até 2025 e mostram aviso de data; ao atualizar, mantenha o tom
  neutro e factual.

## Checklist de uma atualização

1. Backend mudou? `cd backend && python -m pytest -q` e, se possível, rode `wid.build` em cima de uma
   cópia da `gh-pages` para ver o resultado com dados reais.
2. App mudou? Nova entrada no topo de `CHANGELOG` (`WhatsNew.kt`) com emojis e frases curtas.
3. Commit em português, push, e confira os dois workflows no Actions.
4. Mudou o formato do `feed.json`? Campos novos no app sempre com valor padrão (o app antigo e o novo
   convivem com o mesmo JSON).
