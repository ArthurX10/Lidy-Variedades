-- Migration: Add preco_custo column to item_venda table
-- This snapshot is used to calculate accurate profit margins after the fact

ALTER TABLE IF EXISTS item_venda 
ADD COLUMN IF NOT EXISTS preco_custo NUMERIC(19,2);

-- Also add lucro to vendas table if missing (for complete profit tracking)
ALTER TABLE IF EXISTS vendas 
ADD COLUMN IF NOT EXISTS lucro NUMERIC(19,2) NOT NULL DEFAULT 0.00;