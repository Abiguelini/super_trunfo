-- ==============================================================================
-- V7__update_c8_image_url.sql
-- Atualiza cards.image_url da carta C8 (Bothrops pirajai - Jararacuçu-tapete)
-- para a ilustração gerada por IA (Gemini / Google, uso educacional no projeto,
-- otimizada em 800x600 px; ver docs/imagens.md).
-- As demais 31 cartas permanecem com suas fotografias do Wikimedia Commons (V6).
-- ==============================================================================

UPDATE cards
SET image_url = '/images/cards/c8-jararacucu-tapete.jpeg'
WHERE code = 'C8';
