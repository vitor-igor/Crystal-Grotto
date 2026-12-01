# Resultados das consultas JPQL

## 1. Listar expedições por período

**Objetivo:** Listar expedições por período e situação, exibindo apenas código, título, caverna, datas e situação.

```
Expedições entre 2025-01-01T00:00 e 2027-12-31T23:59
--------------------RESULTADOS--------------------
20260001 - Mapeamento da Caverna da Pedra Furada - Caverna da Pedra Furada - 2026-10-05T08:00 - PLANEJADA
20260003 - Levantamento Geológico do Vale Profundo - Caverna do Vale Profundo - 2026-10-20T08:00 - PLANEJADA
20260004 - Avaliação da Galeria Alagada - Gruta das Águas - 2026-11-03T06:30 - PLANEJADA
20260005 - Exploração do Abismo Central - Caverna do Lajedo - 2026-11-10T07:00 - PLANEJADA
```

## 2. Consultar detalhes de uma expedição

**Objetivo:** Carregar os detalhes de uma expedição selecionada, incluindo participantes e seus papéis, sem buscar arquivos binários.

```
Detalhes de participação da Expedição: 20260001 - Mapeamento da Caverna da Pedra Furada - Mapear os principais condutos e registrar as formações geológicas da caverna. - Início: 2026-10-05T08:00  - Término: 2026-10-07T18:00 - 15000.00
--------------------PARTICIPANTES--------------------
Carlos Henrique Souza - GUIA
Maria Silva - PESQUISADOR
```

## 3. Listar coletas de uma expedição

**Objetivo:** Listar as coletas de uma expedição com o setor e o pesquisador responsável.

```
Detalhes de Coletas da Expedição Mapeamento da Caverna da Pedra Furada:
--------------------RESULTADOS--------------------
Ponto de coleta localizado na galeria principal. - Maria Silva - Galeria Principal
```

## 4. Listar amostras de uma coleta

**Objetivo:** Obter as amostras de uma coleta apenas quando o usuário abrir os seus detalhes.

```
Amostras da coleta: Ponto de coleta localizado na galeria principal.:
--------------------RESULTADOS--------------------
Código: 20260001 - BIOLOGICA - DANIFICADA - Perigoso = false
```

## 5. Listar equipamentos disponíveis em um período

**Objetivo:** Consultar equipamentos disponíveis em determinada faixa de datas sem carregar todo o histórico de movimentações.

```
Equipamentos disponíveis entre 2026-06-01T00:00 e 2026-06-10T23:59
--------------------RESULTADOS--------------------
10001 - Capacete de Segurança - CAPACETE - DISPONIVEL
10002 - Lanterna de Cabeça - FONTE_DE_LUZ - DISPONIVEL
10004 - Mosquetão de Segurança - ACESSORIO - DISPONIVEL
```

## 6. Recuperar o mapa do plano de segurança

**Objetivo:** Recuperar o conteúdo binário do mapa associado ao plano de segurança.

```
Tamanho do mapa baixado: 2073 bytes
```

## 7. Recuperar o PDF da autorização ambiental

**Objetivo:** Recuperar o conteúdo binário do PDF assinado associado à autorização ambiental.

```
Tamanho da autorização baixada: 2125 bytes
```

## 8. Recuperar o arquivo do relatório final

**Objetivo:** Recuperar o conteúdo binário do arquivo associado ao relatório final.

```
Tamanho do relatório baixado: 2090 bytes
```
