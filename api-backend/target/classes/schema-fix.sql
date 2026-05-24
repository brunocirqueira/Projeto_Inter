-- Migração manual: remove coluna legada que impedia salvar novas medições.
-- continue-on-error=true em application.properties evita falha se a coluna já não existir.
ALTER TABLE medicoes DROP COLUMN IF EXISTS indice_visceral;
