-- ==============================================================================
-- V3__seed_brazil_endangered_fauna.sql
-- Seed do baralho MVP: Animais Ameaçados do Brasil (32 cartas, 5 atributos, 160 valores).
-- Todas as categorias de ameaça seguem exclusivamente a Portaria MMA nº 148/2022 (ICMBio).
-- Detalhamento completo das fontes e notas em: docs/fontes.md
-- ==============================================================================

-- 1. Baralho
INSERT INTO decks (code, name, description, super_trump_defeated_by_group)
VALUES (
    'brazil-endangered-fauna',
    'Animais Ameaçados do Brasil',
    'Baralho educativo com 32 espécies da fauna brasileira presentes na Lista Nacional Oficial de Espécies Ameaçadas de Extinção (Portaria MMA nº 148/2022).',
    'A'
);

-- 2. Os 5 atributos numéricos do baralho
INSERT INTO attributes (deck_id, code, name, unit, higher_wins, display_order)
SELECT d.id, a.code, a.name, a.unit, a.higher_wins, a.display_order
FROM decks d
CROSS JOIN (
    VALUES
        ('average_weight_kg', 'Peso médio', 'kg', TRUE, 1),
        ('average_length_cm', 'Comprimento médio', 'cm', TRUE, 2),
        ('lifespan_years', 'Longevidade documentada', 'anos', TRUE, 3),
        -- Menor ninhada/postura vence: espécies com menos filhotes por ciclo se recuperam mais devagar
        ('offspring_per_litter', 'Filhotes por ninhada/postura', 'filhotes/ovos', FALSE, 4),
        -- Escala oficial Portaria MMA 148/2022: 1=VU, 2=EN, 3=CR, 4=EW
        ('threat_level', 'Nível de ameaça', 'escala 1-4 (MMA 148/2022)', TRUE, 5)
) AS a(code, name, unit, higher_wins, display_order)
WHERE d.code = 'brazil-endangered-fauna';

-- 3. As 32 cartas (Grupos A-D x 8 cartas; D1 = Super Trunfo)
INSERT INTO cards (
    deck_id, code, card_group, name, scientific_name, category,
    image_url, is_super_trump, fun_fact, fun_fact_source
)
SELECT
    d.id, c.code, c.card_group, c.name, c.scientific_name, c.category,
    c.image_url, c.is_super_trump, c.fun_fact, c.fun_fact_source
FROM decks d
CROSS JOIN (
    VALUES
        -- Grupo A: Mamíferos Terrestres (vencem o Super Trunfo D1)
        ('A1', 'A', 'Onça-pintada', 'Panthera onca', 'Mamíferos Terrestres', '/images/cards/a1-onca-pintada.svg', FALSE,
         'Maior felino das Américas; estudo de 2022 estimou cerca de 1.668 onças-pintadas no Pantanal e mostrou forte impacto dos incêndios no bioma.',
         'De Barros et al., Communications Biology (2022) - https://doi.org/10.1038/s42003-022-03937-1'),

        ('A2', 'A', 'Lobo-guará', 'Chrysocyon brachyurus', 'Mamíferos Terrestres', '/images/cards/a2-lobo-guara.svg', FALSE,
         'Dispersor essencial da fruta-do-lobo (lobeira); no Brasil é classificado como Vulnerável (VU), com estimativa de 5.600 a 6.000 indivíduos maduros.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Chrysocyon_brachyurus/ | Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        ('A3', 'A', 'Mico-leão-dourado', 'Leontopithecus rosalia', 'Mamíferos Terrestres', '/images/cards/a3-mico-leao-dourado.svg', FALSE,
         'Quase extinto nos anos 1970, hoje soma entre 2.500 e 4.800 indivíduos livres no Rio de Janeiro graças à restauração de corredores de Mata Atlântica.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Leontopithecus_rosalia/'),

        ('A4', 'A', 'Muriqui-do-norte', 'Brachyteles hypoxanthus', 'Mamíferos Terrestres', '/images/cards/a4-muriqui-do-norte.svg', FALSE,
         'Maior primata endêmico das Américas; restam cerca de 1.000 indivíduos em fragmentos de Mata Atlântica de MG, ES, BA e RJ.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Brachyteles_hypoxanthus/'),

        ('A5', 'A', 'Tamanduá-bandeira', 'Myrmecophaga tridactyla', 'Mamíferos Terrestres', '/images/cards/a5-tamandua-bandeira.svg', FALSE,
         'Não possui dentes e captura milhares de formigas e cupins por dia com sua língua de até 60 cm; atropelamentos e queimadas são suas maiores ameaças.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Myrmecophaga_tridactyla/'),

        ('A6', 'A', 'Tatu-canastra', 'Priodontes maximus', 'Mamíferos Terrestres', '/images/cards/a6-tatu-canastra.svg', FALSE,
         'Maior tatu do mundo e "engenheiro do ecossistema": suas tocas profundas servem de abrigo térmico para dezenas de outras espécies.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Priodontes_maximus/'),

        ('A7', 'A', 'Cervo-do-pantanal', 'Blastocerus dichotomus', 'Mamíferos Terrestres', '/images/cards/a7-cervo-do-pantanal.svg', FALSE,
         'Maior cervídeo da América do Sul; possui membranas entre os cascos para caminhar em áreas alagadas e concentra cerca de 88% a 90% da população no Pantanal.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Blastocerus_dichotomus/'),

        ('A8', 'A', 'Anta-brasileira', 'Tapirus terrestris', 'Mamíferos Terrestres', '/images/cards/a8-anta-brasileira.svg', FALSE,
         'Maior mamífero terrestre nativo do Brasil, chamada de "jardineira da floresta" por dispersar sementes por longas distâncias; sua gestação dura 13 meses.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Tapirus_terrestris/'),

        -- Grupo B: Fauna Aquática e Marinha
        ('B1', 'B', 'Peixe-boi-marinho', 'Trichechus manatus', 'Fauna Aquática e Marinha', '/images/cards/b1-peixe-boi-marinho.svg', FALSE,
         'Estima-se menos de 2.000 indivíduos na costa brasileira (de Alagoas ao Amapá); pode viver mais de 50 anos e tem apenas 1 filhote a cada 2 ou 3 anos.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Trichechus_manatus/'),

        ('B2', 'B', 'Peixe-boi-da-amazônia', 'Trichechus inunguis', 'Fauna Aquática e Marinha', '/images/cards/b2-peixe-boi-amazonia.svg', FALSE,
         'Menor peixe-boi do mundo e o único exclusivamente de água doce; suas fezes fertilizam os rios amazônicos e impulsionam a cadeia alimentar.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Trichechus_inunguis/'),

        ('B3', 'B', 'Ariranha', 'Pteronura brasiliensis', 'Fauna Aquática e Marinha', '/images/cards/b3-ariranha.svg', FALSE,
         'Maior mustelídeo do planeta; cada indivíduo nasce com uma mancha clara única na garganta que funciona como uma "impressão digital".',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Pteronura_brasiliensis/'),

        ('B4', 'B', 'Boto-cor-de-rosa', 'Inia geoffrensis', 'Fauna Aquática e Marinha', '/images/cards/b4-boto-cor-de-rosa.svg', FALSE,
         'Maior golfinho de rio do mundo; suas vértebras do pescoço não são fundidas, permitindo dobrar a cabeça em 90 graus para nadar entre árvores alagadas.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Inia_geoffrensis/'),

        ('B5', 'B', 'Toninha', 'Pontoporia blainvillei', 'Fauna Aquática e Marinha', '/images/cards/b5-toninha.svg', FALSE,
         'Um dos menores golfinhos do mundo e o cetáceo mais ameaçado do Atlântico Sul ocidental; sua principal ameaça é a captura acidental em redes de emalhe.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Pontoporia_blainvillei/'),

        ('B6', 'B', 'Baleia-franca-austral', 'Eubalaena australis', 'Fauna Aquática e Marinha', '/images/cards/b6-baleia-franca-austral.svg', FALSE,
         'Migra no inverno para o litoral sul do Brasil (especialmente Santa Catarina) para parir e amamentar seu filhote, que nasce com até 6 metros.',
         'NOAA Fisheries - https://www.fisheries.noaa.gov/species/southern-right-whale'),

        ('B7', 'B', 'Boto-cinza', 'Sotalia guianensis', 'Fauna Aquática e Marinha', '/images/cards/b7-boto-cinza.svg', FALSE,
         'Vive em baías e estuários costeiros do Brasil; por habitar áreas próximas às cidades, sofre com poluição sonora, química e redes de pesca.',
         'Wikipedia (ver nota em docs/fontes.md) - https://pt.wikipedia.org/wiki/Boto-cinza'),

        ('B8', 'B', 'Baleia-azul', 'Balaenoptera musculus', 'Fauna Aquática e Marinha', '/images/cards/b8-baleia-azul.svg', FALSE,
         'Maior animal que já existiu na Terra; seu filhote nasce com cerca de 7 metros e pode ganhar até 90 kg por dia durante a amamentação.',
         'NOAA Fisheries - https://www.fisheries.noaa.gov/species/blue-whale'),

        -- Grupo C: Répteis e Peixes
        ('C1', 'C', 'Tartaruga-de-pente', 'Eretmochelys imbricata', 'Répteis e Peixes', '/images/cards/c1-tartaruga-de-pente.svg', FALSE,
         'Alimenta-se de esponjas marinhas e mantém saudáveis os recifes de corais; após décadas de proteção no Brasil, passou de CR (2014) para EN (2022).',
         'Projeto TAMAR - https://www.tamar.org.br/tartaruga.php?cod=19'),

        ('C2', 'C', 'Tartaruga-de-couro', 'Dermochelys coriacea', 'Répteis e Peixes', '/images/cards/c2-tartaruga-de-couro.svg', FALSE,
         'Maior tartaruga marinha do mundo; no Brasil, suas desovas regulares concentram-se quase exclusivamente no litoral norte do Espírito Santo.',
         'Projeto TAMAR - https://www.tamar.org.br/tartaruga.php?cod=22'),

        ('C3', 'C', 'Tartaruga-cabeçuda', 'Caretta caretta', 'Répteis e Peixes', '/images/cards/c3-tartaruga-cabecuda.svg', FALSE,
         'A temperatura da areia do ninho define o sexo dos filhotes (areias mais quentes geram mais fêmeas), tornando-a sensível ao aquecimento global.',
         'Projeto TAMAR - https://www.tamar.org.br/tartaruga.php?cod=18'),

        ('C4', 'C', 'Tubarão-mangona', 'Carcharias taurus', 'Répteis e Peixes', '/images/cards/c4-tubarao-mangona.svg', FALSE,
         'Apesar dos dentes pontiagudos, é um tubarão dócil que gera no máximo 2 filhotes a cada 2 anos, tornando-o extremamente vulnerável à sobrepesca.',
         'Animal Diversity Web - https://animaldiversity.org/accounts/Carcharias_taurus/'),

        ('C5', 'C', 'Cágado-do-paraíba', 'Ranacephala hogei', 'Répteis e Peixes', '/images/cards/c5-cagado-do-paraiba.svg', FALSE,
         'Endêmico da bacia do rio Paraíba do Sul e rios vizinhos na Mata Atlântica; sofre com poluição industrial, esgoto e assoreamento.',
         'Wikipedia (ver nota em docs/fontes.md) - https://pt.wikipedia.org/wiki/C%C3%A1gado-do-para%C3%ADba'),

        ('C6', 'C', 'Jararaca-ilhoa', 'Bothrops insularis', 'Répteis e Peixes', '/images/cards/c6-jararaca-ilhoa.svg', FALSE,
         'Vive exclusivamente na Ilha da Queimada Grande (SP), com apenas 0,43 km², onde evoluiu hábitos arborícolas para caçar aves migratórias.',
         'Wikipedia (ver nota em docs/fontes.md) - https://pt.wikipedia.org/wiki/Jararaca-ilhoa'),

        ('C7', 'C', 'Lagartixa-da-areia', 'Liolaemus lutzae', 'Répteis e Peixes', '/images/cards/c7-lagartixa-da-areia.svg', FALSE,
         'Endêmica das faixas de areia e restingas do Rio de Janeiro; pesa cerca de 8 gramas e depende da vegetação de praia preservada para sobreviver.',
         'Wikipedia (ver nota em docs/fontes.md) - https://en.wikipedia.org/wiki/Liolaemus_lutzae'),

        ('C8', 'C', 'Jararacuçu-tapete', 'Bothrops pirajai', 'Répteis e Peixes', '/images/cards/c8-jararacucu-tapete.svg', FALSE,
         'Serpente endêmica da Mata Atlântica do sul da Bahia; é vivípara (filhotes nascem formados) e depende de matas úmidas preservadas.',
         'Wikipedia (ver nota em docs/fontes.md) - https://en.wikipedia.org/wiki/Bothrops_pirajai'),

        -- Grupo D: Aves (D1 = SUPER TRUNFO)
        ('D1', 'D', 'Ararinha-azul', 'Cyanopsitta spixii', 'Aves', '/images/cards/d1-ararinha-azul.svg', TRUE,
         'Endêmica da Caatinga (Curaçá-BA), desapareceu da natureza em 2000 por causa do tráfico ilegal; desde 2022 participa de projeto histórico de reintrodução.',
         'WikiAves - https://www.wikiaves.com.br/wiki/ararinha-azul'),

        ('D2', 'D', 'Harpia', 'Harpia harpyja', 'Aves', '/images/cards/d2-harpia.svg', FALSE,
         'Maior ave de rapina das Américas; embora ponha 2 ovos, o casal cria apenas 1 filhote a cada 2 ou 3 anos em ninhos no topo de castanheiras.',
         'WikiAves - https://www.wikiaves.com.br/wiki/gaviao-real'),

        ('D3', 'D', 'Ararajuba', 'Guaruba guarouba', 'Aves', '/images/cards/d3-ararajuba.svg', FALSE,
         'Endêmica da Amazônia brasileira e símbolo nacional pelas penas amarelo-ouro e verdes; ameaçada pelo desmatamento e tráfico de fauna.',
         'WikiAves - https://www.wikiaves.com.br/wiki/ararajuba'),

        ('D4', 'D', 'Mutum-de-alagoas', 'Pauxi mitu', 'Aves', '/images/cards/d4-mutum-de-alagoas.svg', FALSE,
         'Extinto na natureza desde o fim dos anos 1970 pela destruição da Mata Atlântica nordestina; sobreviveu em cativeiro e hoje é reintroduzido em Alagoas.',
         'WikiAves - https://www.wikiaves.com.br/wiki/mutum-do-nordeste'),

        ('D5', 'D', 'Papagaio-de-peito-roxo', 'Amazona vinacea', 'Aves', '/images/cards/d5-papagaio-de-peito-roxo.svg', FALSE,
         'Tem forte ligação ecológica com as florestas de araucárias do Sul e Sudeste, onde se alimenta de pinhões e nidifica em ocos de árvores antigas.',
         'WikiAves - https://www.wikiaves.com.br/wiki/papagaio-de-peito-roxo'),

        ('D6', 'D', 'Albatroz-errante', 'Diomedea exulans', 'Aves', '/images/cards/d6-albatroz-errante.svg', FALSE,
         'Maior envergadura entre todas as aves vivas (até 3,5 m) e põe apenas 1 ovo a cada dois anos; sua maior ameaça no mar brasileiro é a captura em espinhéis.',
         'WikiAves - https://www.wikiaves.com.br/wiki/albatroz-gigante'),

        ('D7', 'D', 'Jacutinga', 'Aburria jacutinga', 'Aves', '/images/cards/d7-jacutinga.svg', FALSE,
         'Principal dispersora das sementes da palmeira-juçara na Mata Atlântica; restam cerca de 2.000 a 2.500 adultos em vida livre no Brasil.',
         'WikiAves - https://www.wikiaves.com.br/wiki/jacutinga'),

        ('D8', 'D', 'Arara-azul-de-lear', 'Anodorhynchus leari', 'Aves', '/images/cards/d8-arara-azul-de-lear.svg', FALSE,
         'Endêmica da Caatinga baiana (Raso da Catarina), alimenta-se dos coquinhos da palmeira licuri; graças à conservação, superou 2.200 aves livres.',
         'WikiAves - https://www.wikiaves.com.br/wiki/arara-azul-de-lear')
) AS c(code, card_group, name, scientific_name, category, image_url, is_super_trump, fun_fact, fun_fact_source)
WHERE d.code = 'brazil-endangered-fauna';

-- 4. Os 160 valores numéricos (32 cartas x 5 atributos) com URL completa e faixa original (PM)
INSERT INTO card_attribute_values (card_id, attribute_id, numeric_value, source)
SELECT
    c.id,
    a.id,
    v.numeric_value,
    v.source
FROM decks d
JOIN cards c ON c.deck_id = d.id
JOIN attributes a ON a.deck_id = d.id
JOIN (
    VALUES
        -- A1: Onça-pintada (Panthera onca)
        ('A1', 'average_weight_kg', 83.0000, 'PM (faixa original: 56-110 kg) - https://animaldiversity.org/accounts/Panthera_onca/'),
        ('A1', 'average_length_cm', 148.5000, 'PM (faixa original: 112-185 cm, corpo) - https://animaldiversity.org/accounts/Panthera_onca/'),
        ('A1', 'lifespan_years', 12.0000, 'PM (faixa original: 10-14 anos, média em vida livre) - https://animaldiversity.org/accounts/Panthera_onca/'),
        ('A1', 'offspring_per_litter', 1.4300, 'Média em campo no Pantanal (faixa: 1-2 filhotes) - https://animaldiversity.org/accounts/Panthera_onca/'),
        ('A1', 'threat_level', 1.0000, 'VU (item 673) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- A2: Lobo-guará (Chrysocyon brachyurus)
        ('A2', 'average_weight_kg', 25.0000, 'PM (faixa original: 20-30 kg) - https://animaldiversity.org/accounts/Chrysocyon_brachyurus/'),
        ('A2', 'average_length_cm', 135.0000, 'PM (faixa original: 125-145 cm, corpo) - https://animaldiversity.org/accounts/Chrysocyon_brachyurus/'),
        ('A2', 'lifespan_years', 11.0000, 'PM (faixa original: 10-12 anos, média em vida livre) - https://animaldiversity.org/accounts/Chrysocyon_brachyurus/'),
        ('A2', 'offspring_per_litter', 2.5000, 'PM (faixa original: 2-3 filhotes) - https://animaldiversity.org/accounts/Chrysocyon_brachyurus/'),
        ('A2', 'threat_level', 1.0000, 'VU (item 664) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- A3: Mico-leão-dourado (Leontopithecus rosalia)
        ('A3', 'average_weight_kg', 0.6000, 'PM (faixa original: 0,5-0,7 kg) - https://animaldiversity.org/accounts/Leontopithecus_rosalia/'),
        ('A3', 'average_length_cm', 58.0000, 'Média total com cauda - https://animaldiversity.org/accounts/Leontopithecus_rosalia/'),
        ('A3', 'lifespan_years', 8.0000, 'Média em vida livre - https://animaldiversity.org/accounts/Leontopithecus_rosalia/'),
        ('A3', 'offspring_per_litter', 2.0000, 'Gêmeos mais frequentes (~65% dos partos) - https://animaldiversity.org/accounts/Leontopithecus_rosalia/'),
        ('A3', 'threat_level', 2.0000, 'EN (item 706) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- A4: Muriqui-do-norte (Brachyteles hypoxanthus)
        ('A4', 'average_weight_kg', 9.3000, 'PM (faixa original: 8,4-10,2 kg) - https://animaldiversity.org/accounts/Brachyteles_hypoxanthus/'),
        ('A4', 'average_length_cm', 125.0000, 'PM (faixa original: 120-130 cm, total) - https://animaldiversity.org/accounts/Brachyteles_hypoxanthus/'),
        ('A4', 'lifespan_years', 40.0000, 'Vida livre documentada em monitoramentos de longo prazo - https://animaldiversity.org/accounts/Brachyteles_hypoxanthus/'),
        ('A4', 'offspring_per_litter', 1.0000, '1 filhote por gestação - https://animaldiversity.org/accounts/Brachyteles_hypoxanthus/'),
        ('A4', 'threat_level', 3.0000, 'CR (item 697) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- A5: Tamanduá-bandeira (Myrmecophaga tridactyla)
        ('A5', 'average_weight_kg', 30.0000, 'PM (faixa original: 20-40 kg) - https://animaldiversity.org/accounts/Myrmecophaga_tridactyla/'),
        ('A5', 'average_length_cm', 200.0000, 'PM (faixa original: 180-220 cm, total) - https://animaldiversity.org/accounts/Myrmecophaga_tridactyla/'),
        ('A5', 'lifespan_years', 15.0000, 'Média em vida livre (máx. 31 anos em cativeiro) - https://animaldiversity.org/accounts/Myrmecophaga_tridactyla/'),
        ('A5', 'offspring_per_litter', 1.0000, '1 filhote por gestação - https://animaldiversity.org/accounts/Myrmecophaga_tridactyla/'),
        ('A5', 'threat_level', 1.0000, 'VU (item 687) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- A6: Tatu-canastra (Priodontes maximus)
        ('A6', 'average_weight_kg', 35.0000, 'PM (faixa original: 20-50 kg) - https://animaldiversity.org/accounts/Priodontes_maximus/'),
        ('A6', 'average_length_cm', 135.0000, 'PM (faixa original: 120-150 cm, total) - https://animaldiversity.org/accounts/Priodontes_maximus/'),
        ('A6', 'lifespan_years', 13.5000, 'PM (faixa original: 12-15 anos, média em vida livre; máx. 15 anos em cativeiro) - https://genomics.senescence.info/species/entry.php?species=Priodontes_maximus'),
        ('A6', 'offspring_per_litter', 1.0000, '1 filhote por gestação - https://animaldiversity.org/accounts/Priodontes_maximus/'),
        ('A6', 'threat_level', 1.0000, 'VU (item 683) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- A7: Cervo-do-pantanal (Blastocerus dichotomus)
        ('A7', 'average_weight_kg', 125.0000, 'PM (faixa original: 100-150 kg) - https://animaldiversity.org/accounts/Blastocerus_dichotomus/'),
        ('A7', 'average_length_cm', 190.0000, 'PM (faixa original: 180-200 cm, corpo) - https://animaldiversity.org/accounts/Blastocerus_dichotomus/'),
        ('A7', 'lifespan_years', 12.5000, 'PM (faixa original: 10-15 anos, média em vida livre) - https://animaldiversity.org/accounts/Blastocerus_dichotomus/'),
        ('A7', 'offspring_per_litter', 1.0000, '1 filhote por gestação - https://animaldiversity.org/accounts/Blastocerus_dichotomus/'),
        ('A7', 'threat_level', 1.0000, 'VU (item 675) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- A8: Anta-brasileira (Tapirus terrestris)
        ('A8', 'average_weight_kg', 225.0000, 'PM (faixa original: 150-300 kg) - https://animaldiversity.org/accounts/Tapirus_terrestris/'),
        ('A8', 'average_length_cm', 205.0000, 'PM (faixa original: 170-240 cm, corpo) - https://animaldiversity.org/accounts/Tapirus_terrestris/'),
        ('A8', 'lifespan_years', 27.5000, 'PM (faixa original: 25-30 anos, média em vida livre) - https://animaldiversity.org/accounts/Tapirus_terrestris/'),
        ('A8', 'offspring_per_litter', 1.0000, '1 filhote por gestação (13 meses) - https://animaldiversity.org/accounts/Tapirus_terrestris/'),
        ('A8', 'threat_level', 1.0000, 'VU (item 685) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- B1: Peixe-boi-marinho (Trichechus manatus)
        ('B1', 'average_weight_kg', 700.0000, 'Média adulta documentada - https://animaldiversity.org/accounts/Trichechus_manatus/'),
        ('B1', 'average_length_cm', 350.0000, 'Média adulta documentada - https://animaldiversity.org/accounts/Trichechus_manatus/'),
        ('B1', 'lifespan_years', 55.0000, 'PM (faixa original: 50-60 anos, média em vida livre; máx. 69 anos em cativeiro) - https://genomics.senescence.info/species/entry.php?species=Trichechus_manatus'),
        ('B1', 'offspring_per_litter', 1.0000, '1 filhote por gestação - https://animaldiversity.org/accounts/Trichechus_manatus/'),
        ('B1', 'threat_level', 2.0000, 'EN (item 764) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- B2: Peixe-boi-da-amazônia (Trichechus inunguis)
        ('B2', 'average_weight_kg', 300.0000, 'Média adulta documentada - https://animaldiversity.org/accounts/Trichechus_inunguis/'),
        ('B2', 'average_length_cm', 225.0000, 'PM (faixa original: 200-250 cm) - https://animaldiversity.org/accounts/Trichechus_inunguis/'),
        ('B2', 'lifespan_years', 40.0000, 'Máximo documentado em cativeiro (AnAge) - https://genomics.senescence.info/species/entry.php?species=Trichechus_inunguis'),
        ('B2', 'offspring_per_litter', 1.0000, '1 filhote por gestação - https://animaldiversity.org/accounts/Trichechus_inunguis/'),
        ('B2', 'threat_level', 1.0000, 'VU (item 763) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- B3: Ariranha (Pteronura brasiliensis)
        ('B3', 'average_weight_kg', 33.5000, 'PM (faixa original: 22-45 kg) - https://animaldiversity.org/accounts/Pteronura_brasiliensis/'),
        ('B3', 'average_length_cm', 175.0000, 'PM (faixa original: 170-180 cm, total) - https://animaldiversity.org/accounts/Pteronura_brasiliensis/'),
        ('B3', 'lifespan_years', 11.5000, 'PM (faixa original: 10-13 anos, média em vida livre; máx. 17,3 anos em cativeiro) - https://animaldiversity.org/accounts/Pteronura_brasiliensis/'),
        ('B3', 'offspring_per_litter', 2.5000, 'PM (faixa original: 2-3 filhotes; variação 1-5) - https://animaldiversity.org/accounts/Pteronura_brasiliensis/'),
        ('B3', 'threat_level', 1.0000, 'VU (item 674) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- B4: Boto-cor-de-rosa (Inia geoffrensis)
        ('B4', 'average_weight_kg', 170.0000, 'PM (faixa original: 150-190 kg, fêmeas/machos) - https://animaldiversity.org/accounts/Inia_geoffrensis/'),
        ('B4', 'average_length_cm', 235.0000, 'PM (faixa original: 215-255 cm) - https://animaldiversity.org/accounts/Inia_geoffrensis/'),
        ('B4', 'lifespan_years', 31.3000, 'Máximo documentado em cativeiro (AnAge) - https://genomics.senescence.info/species/entry.php?species=Inia_geoffrensis'),
        ('B4', 'offspring_per_litter', 1.0000, '1 filhote por gestação (~13 meses) - https://animaldiversity.org/accounts/Inia_geoffrensis/'),
        ('B4', 'threat_level', 2.0000, 'EN (item 760) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- B5: Toninha (Pontoporia blainvillei)
        ('B5', 'average_weight_kg', 45.0000, 'PM (faixa original: 35-55 kg) - https://animaldiversity.org/accounts/Pontoporia_blainvillei/'),
        ('B5', 'average_length_cm', 151.5000, 'PM (faixa original: 128-175 cm) - https://animaldiversity.org/accounts/Pontoporia_blainvillei/'),
        ('B5', 'lifespan_years', 17.5000, 'PM (faixa original: 15-20 anos, média em vida livre) - https://animaldiversity.org/accounts/Pontoporia_blainvillei/'),
        ('B5', 'offspring_per_litter', 1.0000, '1 filhote por gestação - https://animaldiversity.org/accounts/Pontoporia_blainvillei/'),
        ('B5', 'threat_level', 3.0000, 'CR (item 762) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- B6: Baleia-franca-austral (Eubalaena australis)
        ('B6', 'average_weight_kg', 50000.0000, 'PM (faixa original: 40.000-60.000 kg) - https://www.fisheries.noaa.gov/species/southern-right-whale'),
        ('B6', 'average_length_cm', 1650.0000, 'PM (faixa original: 1.500-1.800 cm) - https://www.fisheries.noaa.gov/species/southern-right-whale'),
        ('B6', 'lifespan_years', 70.0000, 'Máximo documentado em vida livre (AnAge) - https://genomics.senescence.info/species/entry.php?species=Eubalaena_australis'),
        ('B6', 'offspring_per_litter', 1.0000, '1 filhote a cada ~3 anos - https://animaldiversity.org/accounts/Eubalaena_australis/'),
        ('B6', 'threat_level', 2.0000, 'EN (item 753) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- B7: Boto-cinza (Sotalia guianensis) - fonte secundária registrada em docs/fontes.md
        ('B7', 'average_weight_kg', 105.5000, 'PM (faixa original: 90-121 kg; fonte secundária) - https://en.wikipedia.org/wiki/Guiana_dolphin'),
        ('B7', 'average_length_cm', 195.0000, 'PM (faixa original: 170-220 cm; fonte secundária) - https://en.wikipedia.org/wiki/Guiana_dolphin'),
        ('B7', 'lifespan_years', 32.5000, 'PM (faixa original: 30-35 anos, média em vida livre; fonte secundária) - https://en.wikipedia.org/wiki/Guiana_dolphin'),
        ('B7', 'offspring_per_litter', 1.0000, '1 filhote por gestação (11-12 meses; fonte secundária) - https://en.wikipedia.org/wiki/Guiana_dolphin'),
        ('B7', 'threat_level', 1.0000, 'VU (item 757) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- B8: Baleia-azul (Balaenoptera musculus)
        ('B8', 'average_weight_kg', 125000.0000, 'PM (faixa original: 100.000-150.000 kg) - https://www.fisheries.noaa.gov/species/blue-whale'),
        ('B8', 'average_length_cm', 2700.0000, 'PM (faixa original: 2.400-3.000 cm) - https://www.fisheries.noaa.gov/species/blue-whale'),
        ('B8', 'lifespan_years', 85.0000, 'PM (faixa original: 80-90 anos, média em vida livre; máx. 110 anos AnAge) - https://www.fisheries.noaa.gov/species/blue-whale'),
        ('B8', 'offspring_per_litter', 1.0000, '1 filhote a cada 2-3 anos - https://animaldiversity.org/accounts/Balaenoptera_musculus/'),
        ('B8', 'threat_level', 3.0000, 'CR (item 755) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- C1: Tartaruga-de-pente (Eretmochelys imbricata)
        ('C1', 'average_weight_kg', 72.5000, 'PM (faixa original: 60-85 kg) - https://www.tamar.org.br/tartaruga.php?cod=19'),
        ('C1', 'average_length_cm', 92.0000, 'Média curvilínea do casco no Brasil - https://www.tamar.org.br/tartaruga.php?cod=19'),
        ('C1', 'lifespan_years', 55.0000, 'PM (faixa original: 50-60 anos, média em vida livre) - https://www.fisheries.noaa.gov/species/hawksbill-turtle'),
        ('C1', 'offspring_per_litter', 125.0000, 'PM (faixa original: 100-150 ovos por ninho) - https://www.tamar.org.br/tartaruga.php?cod=19'),
        ('C1', 'threat_level', 2.0000, 'EN (item 403) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- C2: Tartaruga-de-couro (Dermochelys coriacea)
        ('C2', 'average_weight_kg', 400.0000, 'PM (faixa original: 300-500 kg) - https://www.tamar.org.br/tartaruga.php?cod=22'),
        ('C2', 'average_length_cm', 160.0000, 'Média do casco (faixa original: 124-182 cm) - https://www.tamar.org.br/tartaruga.php?cod=22'),
        ('C2', 'lifespan_years', 30.0000, 'Máximo documentado em cativeiro (AnAge; vida livre não estabelecida) - https://genomics.senescence.info/species/entry.php?species=Dermochelys_coriacea'),
        ('C2', 'offspring_per_litter', 90.0000, 'Média de ~90 ovos viáveis por desova - https://www.tamar.org.br/tartaruga.php?cod=22'),
        ('C2', 'threat_level', 3.0000, 'CR (item 405) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- C3: Tartaruga-cabeçuda (Caretta caretta)
        ('C3', 'average_weight_kg', 140.0000, 'PM (faixa original: 100-180 kg) - https://www.tamar.org.br/tartaruga.php?cod=18'),
        ('C3', 'average_length_cm', 106.5000, 'PM (faixa original: 90-123 cm, casco) - https://www.tamar.org.br/tartaruga.php?cod=18'),
        ('C3', 'lifespan_years', 77.0000, 'Máximo documentado em vida livre (AnAge) - https://genomics.senescence.info/species/entry.php?species=Caretta_caretta'),
        ('C3', 'offspring_per_litter', 125.0000, 'PM (faixa original: 120-130 ovos por ninho) - https://www.tamar.org.br/tartaruga.php?cod=18'),
        ('C3', 'threat_level', 1.0000, 'VU (item 402) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- C4: Tubarão-mangona (Carcharias taurus)
        ('C4', 'average_weight_kg', 102.5000, 'PM (faixa original média: 95-110 kg) - https://animaldiversity.org/accounts/Carcharias_taurus/'),
        ('C4', 'average_length_cm', 250.0000, 'Comprimento comum adulto - https://www.fishbase.se/summary/Carcharias-taurus.html'),
        ('C4', 'lifespan_years', 12.0000, 'Máximo documentado em vida livre (AnAge) - https://genomics.senescence.info/species/entry.php?species=Carcharias_taurus'),
        ('C4', 'offspring_per_litter', 1.5000, 'PM (faixa original: 1-2 filhotes por gestação) - https://animaldiversity.org/accounts/Carcharias_taurus/'),
        ('C4', 'threat_level', 3.0000, 'CR (item 324) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- C5: Cágado-do-paraíba (Ranacephala hogei) - ver nota em docs/fontes.md
        ('C5', 'average_weight_kg', 2.2500, 'PM (faixa original: 1,5-3,0 kg; fonte secundária) - https://en.wikipedia.org/wiki/Hoge%27s_side-necked_turtle'),
        ('C5', 'average_length_cm', 30.0000, 'PM (faixa original: 25-35 cm, carapaça) - https://reptile-database.reptarium.cz/species?genus=Ranacephala&species=hogei'),
        ('C5', 'lifespan_years', 25.0000, 'PM (faixa original: 20-30 anos, média em vida livre; fonte secundária) - https://pt.wikipedia.org/wiki/C%C3%A1gado-do-para%C3%ADba'),
        ('C5', 'offspring_per_litter', 7.0000, 'PM (faixa original: 4-10 ovos por postura; fonte secundária) - https://en.wikipedia.org/wiki/Hoge%27s_side-necked_turtle'),
        ('C5', 'threat_level', 1.0000, 'VU (item 401) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- C6: Jararaca-ilhoa (Bothrops insularis) - ver nota em docs/fontes.md
        ('C6', 'average_weight_kg', 0.2500, 'PM (faixa original: 0,1-0,4 kg; fonte secundária) - https://en.wikipedia.org/wiki/Bothrops_insularis'),
        ('C6', 'average_length_cm', 60.0000, 'PM (faixa original: 50-70 cm) - https://reptile-database.reptarium.cz/species?genus=Bothrops&species=insularis'),
        ('C6', 'lifespan_years', 17.5000, 'PM (faixa original: 15-20 anos, máximo documentado em cativeiro; fonte secundária) - https://pt.wikipedia.org/wiki/Jararaca-ilhoa'),
        ('C6', 'offspring_per_litter', 6.0000, 'PM (faixa original: 2-10 filhotes, vivípara; fonte secundária) - https://en.wikipedia.org/wiki/Bothrops_insularis'),
        ('C6', 'threat_level', 3.0000, 'CR (item 397) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- C7: Lagartixa-da-areia (Liolaemus lutzae) - ver nota em docs/fontes.md
        ('C7', 'average_weight_kg', 0.0080, 'PM (faixa original: 4-12 g = 0,0040-0,0120 kg; fonte secundária) - https://en.wikipedia.org/wiki/Liolaemus_lutzae'),
        ('C7', 'average_length_cm', 13.5000, 'PM (faixa original: 12-15 cm, total) - https://reptile-database.reptarium.cz/species?genus=Liolaemus&species=lutzae'),
        ('C7', 'lifespan_years', 3.5000, 'PM (faixa original: 2-5 anos, média em vida livre; fonte secundária) - https://en.wikipedia.org/wiki/Liolaemus_lutzae'),
        ('C7', 'offspring_per_litter', 4.0000, 'PM (faixa original: 2-6 ovos por postura; fonte secundária) - https://en.wikipedia.org/wiki/Liolaemus_lutzae'),
        ('C7', 'threat_level', 3.0000, 'CR (item 376) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- C8: Jararacuçu-tapete (Bothrops pirajai) - ver nota em docs/fontes.md
        ('C8', 'average_weight_kg', 1.0000, 'PM (faixa original: 0,5-1,5 kg; fonte secundária) - https://en.wikipedia.org/wiki/Bothrops_pirajai'),
        ('C8', 'average_length_cm', 125.0000, 'PM (faixa original: 100-150 cm) - https://reptile-database.reptarium.cz/species?genus=Bothrops&species=pirajai'),
        ('C8', 'lifespan_years', 15.0000, 'PM (faixa original: 10-20 anos, máximo documentado em cativeiro; fonte secundária) - https://en.wikipedia.org/wiki/Bothrops_pirajai'),
        ('C8', 'offspring_per_litter', 17.5000, 'PM (faixa original: 10-25 filhotes, vivípara; fonte secundária) - https://en.wikipedia.org/wiki/Bothrops_pirajai'),
        ('C8', 'threat_level', 2.0000, 'EN (item 400) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- D1: Ararinha-azul (Cyanopsitta spixii) - SUPER TRUNFO
        ('D1', 'average_weight_kg', 0.3480, 'PM (faixa original: 286-410 g) - https://animaldiversity.org/accounts/Cyanopsitta_spixii/'),
        ('D1', 'average_length_cm', 56.0000, 'PM (faixa original: 55-57 cm) - https://www.wikiaves.com.br/wiki/ararinha-azul'),
        ('D1', 'lifespan_years', 27.0000, 'Máximo documentado em cativeiro (AnAge; 20-30 anos em vida livre) - https://genomics.senescence.info/species/entry.php?species=Cyanopsitta_spixii'),
        ('D1', 'offspring_per_litter', 2.5000, 'PM (faixa original: 2-3 ovos por postura) - https://animaldiversity.org/accounts/Cyanopsitta_spixii/'),
        ('D1', 'threat_level', 3.0000, 'CR (item 637) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- D2: Harpia (Harpia harpyja)
        ('D2', 'average_weight_kg', 6.5000, 'PM (faixa original: 4-9 kg, machos/fêmeas) - https://animaldiversity.org/accounts/Harpia_harpyja/'),
        ('D2', 'average_length_cm', 110.0000, 'PM (faixa original: 105-115 cm) - https://www.wikiaves.com.br/wiki/gaviao-real'),
        ('D2', 'lifespan_years', 30.0000, 'PM (faixa original: 25-35 anos, média em vida livre) - https://animaldiversity.org/accounts/Harpia_harpyja/'),
        ('D2', 'offspring_per_litter', 2.0000, '2 ovos por postura (cria apenas 1 filhote) - https://animaldiversity.org/accounts/Harpia_harpyja/'),
        ('D2', 'threat_level', 1.0000, 'VU (item 408) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- D3: Ararajuba (Guaruba guarouba)
        ('D3', 'average_weight_kg', 0.2750, 'PM (faixa original: 250-300 g) - https://www.wikiaves.com.br/wiki/ararajuba'),
        ('D3', 'average_length_cm', 34.5000, 'PM (faixa original: 34-35 cm) - https://www.wikiaves.com.br/wiki/ararajuba'),
        ('D3', 'lifespan_years', 23.2000, 'Máximo documentado em cativeiro (AnAge) - https://genomics.senescence.info/species/entry.php?species=Guaruba_guarouba'),
        ('D3', 'offspring_per_litter', 3.0000, 'PM (faixa original: 2-4 ovos por postura) - https://www.wikiaves.com.br/wiki/ararajuba'),
        ('D3', 'threat_level', 1.0000, 'VU (item 638) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- D4: Mutum-de-alagoas (Pauxi mitu)
        ('D4', 'average_weight_kg', 2.8500, 'PM (faixa original: 2,74-2,96 kg) - https://www.wikiaves.com.br/wiki/mutum-do-nordeste'),
        ('D4', 'average_length_cm', 86.5000, 'PM (faixa original: 83-90 cm) - https://www.wikiaves.com.br/wiki/mutum-do-nordeste'),
        ('D4', 'lifespan_years', 30.0000, 'Máximo documentado em cativeiro - https://www.wikiaves.com.br/wiki/mutum-do-nordeste'),
        ('D4', 'offspring_per_litter', 2.0000, 'Média de 2 ovos por postura (faixa: 1-3) - https://www.wikiaves.com.br/wiki/mutum-do-nordeste'),
        ('D4', 'threat_level', 4.0000, 'EW (item 452) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- D5: Papagaio-de-peito-roxo (Amazona vinacea)
        ('D5', 'average_weight_kg', 0.3500, 'PM (faixa original: 300-400 g) - https://www.wikiaves.com.br/wiki/papagaio-de-peito-roxo'),
        ('D5', 'average_length_cm', 31.0000, 'PM (faixa original: 30-32 cm) - https://www.wikiaves.com.br/wiki/papagaio-de-peito-roxo'),
        ('D5', 'lifespan_years', 30.0000, 'Máximo documentado em cativeiro - https://www.wikiaves.com.br/wiki/papagaio-de-peito-roxo'),
        ('D5', 'offspring_per_litter', 3.0000, 'PM (faixa original: 2-4 ovos por postura) - https://www.wikiaves.com.br/wiki/papagaio-de-peito-roxo'),
        ('D5', 'threat_level', 1.0000, 'VU (item 634) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- D6: Albatroz-errante (Diomedea exulans)
        ('D6', 'average_weight_kg', 10.0000, 'PM (faixa original: 8-12 kg) - https://animaldiversity.org/accounts/Diomedea_exulans/'),
        ('D6', 'average_length_cm', 121.0000, 'PM (faixa original: 107-135 cm, corpo; envergadura até 3,5 m) - https://animaldiversity.org/accounts/Diomedea_exulans/'),
        ('D6', 'lifespan_years', 50.0000, 'Máximo documentado em vida livre (AnAge) - https://genomics.senescence.info/species/entry.php?species=Diomedea_exulans'),
        ('D6', 'offspring_per_litter', 1.0000, '1 ovo a cada 2 anos - https://animaldiversity.org/accounts/Diomedea_exulans/'),
        ('D6', 'threat_level', 3.0000, 'CR (item 622) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- D7: Jacutinga (Aburria jacutinga)
        ('D7', 'average_weight_kg', 1.2500, 'PM (faixa original: 1,1-1,4 kg) - https://www.wikiaves.com.br/wiki/jacutinga'),
        ('D7', 'average_length_cm', 75.0000, 'Média adulta documentada - https://www.wikiaves.com.br/wiki/jacutinga'),
        ('D7', 'lifespan_years', 15.0000, 'PM (faixa original: 10-20 anos, máximo documentado em cativeiro) - https://www.wikiaves.com.br/wiki/jacutinga'),
        ('D7', 'offspring_per_litter', 3.5000, 'PM (faixa original: 3-4 ovos por postura) - https://www.wikiaves.com.br/wiki/jacutinga'),
        ('D7', 'threat_level', 2.0000, 'EN (item 447) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf'),

        -- D8: Arara-azul-de-lear (Anodorhynchus leari)
        ('D8', 'average_weight_kg', 1.0750, 'PM (faixa original: 0,95-1,20 kg) - https://www.wikiaves.com.br/wiki/arara-azul-de-lear'),
        ('D8', 'average_length_cm', 72.5000, 'PM (faixa original: 70-75 cm) - https://www.wikiaves.com.br/wiki/arara-azul-de-lear'),
        ('D8', 'lifespan_years', 38.3000, 'Máximo documentado em cativeiro (AnAge) - https://genomics.senescence.info/species/entry.php?species=Anodorhynchus_leari'),
        ('D8', 'offspring_per_litter', 2.5000, 'PM (faixa original: 2-3 ovos por postura) - https://www.wikiaves.com.br/wiki/arara-azul-de-lear'),
        ('D8', 'threat_level', 2.0000, 'EN (item 635) - Portaria MMA 148/2022 - https://www.gov.br/icmbio/pt-br/assuntos/centros-de-pesquisa/aves-silvestres/arquivos/portaria-148-2022.pdf')
) AS v(card_code, attr_code, numeric_value, source)
  ON v.card_code = c.code AND v.attr_code = a.code
WHERE d.code = 'brazil-endangered-fauna';
