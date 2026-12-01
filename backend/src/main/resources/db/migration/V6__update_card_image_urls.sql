-- ==============================================================================
-- V6__update_card_image_urls.sql
-- Atualiza cards.image_url para as 31 fotos reais de licença livre baixadas do
-- Wikimedia Commons (CC0, Domínio Público, CC BY e CC BY-SA), verificadas pelo
-- nome científico na página de origem (ver docs/imagens.md).
-- A carta C8 (Bothrops pirajai) não possui foto verificada com licença livre no
-- Wikimedia Commons e mantém o fallback visual por grupo.
-- ==============================================================================

UPDATE cards SET image_url = '/images/cards/a1-onca-pintada.jpg' WHERE code = 'A1';
UPDATE cards SET image_url = '/images/cards/a2-lobo-guara.jpg' WHERE code = 'A2';
UPDATE cards SET image_url = '/images/cards/a3-mico-leao-dourado.jpg' WHERE code = 'A3';
UPDATE cards SET image_url = '/images/cards/a4-muriqui-do-norte.jpg' WHERE code = 'A4';
UPDATE cards SET image_url = '/images/cards/a5-tamandua-bandeira.jpg' WHERE code = 'A5';
UPDATE cards SET image_url = '/images/cards/a6-tatu-canastra.jpg' WHERE code = 'A6';
UPDATE cards SET image_url = '/images/cards/a7-cervo-do-pantanal.jpg' WHERE code = 'A7';
UPDATE cards SET image_url = '/images/cards/a8-anta-brasileira.jpg' WHERE code = 'A8';

UPDATE cards SET image_url = '/images/cards/b1-peixe-boi-marinho.jpg' WHERE code = 'B1';
UPDATE cards SET image_url = '/images/cards/b2-peixe-boi-amazonia.jpg' WHERE code = 'B2';
UPDATE cards SET image_url = '/images/cards/b3-ariranha.jpg' WHERE code = 'B3';
UPDATE cards SET image_url = '/images/cards/b4-boto-cor-de-rosa.jpg' WHERE code = 'B4';
UPDATE cards SET image_url = '/images/cards/b5-toninha.jpg' WHERE code = 'B5';
UPDATE cards SET image_url = '/images/cards/b6-baleia-franca-austral.jpg' WHERE code = 'B6';
UPDATE cards SET image_url = '/images/cards/b7-boto-cinza.jpg' WHERE code = 'B7';
UPDATE cards SET image_url = '/images/cards/b8-baleia-azul.jpg' WHERE code = 'B8';

UPDATE cards SET image_url = '/images/cards/c1-tartaruga-de-pente.jpg' WHERE code = 'C1';
UPDATE cards SET image_url = '/images/cards/c2-tartaruga-de-couro.jpg' WHERE code = 'C2';
UPDATE cards SET image_url = '/images/cards/c3-tartaruga-cabecuda.jpg' WHERE code = 'C3';
UPDATE cards SET image_url = '/images/cards/c4-tubarao-mangona.jpg' WHERE code = 'C4';
UPDATE cards SET image_url = '/images/cards/c5-cagado-do-paraiba.jpg' WHERE code = 'C5';
UPDATE cards SET image_url = '/images/cards/c6-jararaca-ilhoa.jpg' WHERE code = 'C6';
UPDATE cards SET image_url = '/images/cards/c7-lagartixa-da-areia.jpg' WHERE code = 'C7';
-- C8 (Bothrops pirajai): sem foto verificada de licença livre -> mantém fallback visual por grupo

UPDATE cards SET image_url = '/images/cards/d1-ararinha-azul.jpg' WHERE code = 'D1';
UPDATE cards SET image_url = '/images/cards/d2-harpia.jpg' WHERE code = 'D2';
UPDATE cards SET image_url = '/images/cards/d3-ararajuba.jpg' WHERE code = 'D3';
UPDATE cards SET image_url = '/images/cards/d4-mutum-de-alagoas.webp' WHERE code = 'D4';
UPDATE cards SET image_url = '/images/cards/d5-papagaio-de-peito-roxo.jpg' WHERE code = 'D5';
UPDATE cards SET image_url = '/images/cards/d6-albatroz-errante.jpg' WHERE code = 'D6';
UPDATE cards SET image_url = '/images/cards/d7-jacutinga.jpg' WHERE code = 'D7';
UPDATE cards SET image_url = '/images/cards/d8-arara-azul-de-lear.jpg' WHERE code = 'D8';
