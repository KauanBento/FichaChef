-- ============================================================================
-- FichaChef - Garante unicidade do nome das receitas no cardápio
-- ============================================================================

ALTER TABLE receitas
    ADD CONSTRAINT uk_receitas_nome UNIQUE (nome);
