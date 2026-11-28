# Resultados das medições

Ambiente: Intel Core i5-9600KF 3,70 GHz (6 núcleos / 6 threads), 16 GB de RAM, Windows 11, Oracle JDK 26.0.2,
Maven 3.10.2, Apache Pekko 1.1.2, `MAVEN_OPTS=-Xmx4g`. Metodologia: 2 aquecimentos descartados + 5 repetições,
média ± desvio padrão (ms), `System.nanoTime()`. Speedup = tempo sequencial / tempo da versão concorrente.

Substitua/complemente este arquivo com as saídas brutas (`etapa1.txt`, `etapa2.txt`, `etapa3.txt`) se desejar.

## Etapa 1 – Geração de dados (ms)
| Arquivo (registros) | Sequencial | 1 thread | 2 threads | 4 threads | 8 threads |
|---|---|---|---|---|---|
| Pequeno (1.000) | 4,4 ± 1,4 | 4,6 ± 0,2 (0,98x) | 3,8 ± 0,6 (1,17x) | 3,8 ± 0,8 (1,17x) | 3,6 ± 0,7 (1,24x) |
| Médio (100.000) | 55,7 ± 2,6 | 45,0 ± 2,6 (1,24x) | 25,3 ± 0,6 (2,20x) | 18,9 ± 2,4 (2,95x) | 17,1 ± 1,4 (3,26x) |
| Grande (1.000.000) | 537,3 ± 54,0 | 433,2 ± 10,7 (1,24x) | 232,9 ± 25,1 (2,31x) | 129,3 ± 4,0 (4,16x) | 141,8 ± 7,3 (3,79x) |
| Gigante (3.000.000) | 1603,2 ± 13,9 | 1264,7 ± 17,3 (1,27x) | 708,6 ± 58,2 (2,26x) | 575,1 ± 399,8 (2,79x) | 458,0 ± 65,0 (3,50x) |

## Etapa 2 – Leitura e construção dos objetos (ms)
| Arquivo (registros) | Sequencial | 1 thread | 2 threads | 4 threads | 8 threads |
|---|---|---|---|---|---|
| Pequeno (1.000) | 4,4 ± 0,8 | 4,4 ± 1,5 (1,01x) | 2,9 ± 0,2 (1,52x) | 2,6 ± 0,7 (1,69x) | 2,3 ± 0,1 (1,92x) |
| Médio (100.000) | 129,8 ± 8,9 | 136,1 ± 11,4 (0,95x) | 66,9 ± 5,1 (1,94x) | 40,9 ± 3,4 (3,17x) | 32,8 ± 2,2 (3,96x) |
| Grande (1.000.000) | 1404,7 ± 77,5 | 1370,2 ± 125,7 (1,03x) | 835,5 ± 43,6 (1,68x) | 542,6 ± 47,0 (2,59x) | 475,8 ± 60,6 (2,95x) |
| Gigante (3.000.000) | 4052,8 ± 90,1 | 4063,4 ± 99,9 (1,00x) | 2507,9 ± 70,4 (1,62x) | 1716,7 ± 62,7 (2,36x) | 1532,2 ± 49,1 (2,65x) |

## Etapa 3 – Simulação (100.000 itens iniciais, 1.000.000 de operações: 50% buscar, 25% adicionar, 25% remover)
| Repositório / clientes | Tempo (ms) | Speedup | Tamanho final | Adicionados / removidos | Consistente |
|---|---|---|---|---|---|
| Sequencial / 1 | 57,6 ± 13,8 | 1,00 | — | — | sim |
| Locks / 1 | 82,0 ± 12,0 | 0,70 | 258359 | +250115 / −91756 | sim |
| Locks / 2 | 173,2 ± 16,3 | 0,33 | 258306 | +249963 / −91657 | sim |
| Locks / 4 | 261,9 ± 2,1 | 0,22 | 258105 | +249935 / −91830 | sim |
| Locks / 8 | 326,3 ± 3,4 | 0,18 | 257375 | +249192 / −91817 | sim |
| Atores / 1 | 13241,1 ± 2404,4 | 0,004 | 258359 | +250115 / −91756 | sim |
| Atores / 2 | 4347,7 ± 393,3 | 0,013 | 258306 | +249963 / −91657 | sim |
| Atores / 4 | 2147,1 ± 8,7 | 0,027 | 258105 | +249935 / −91830 | sim |
| Atores / 8 | 2289,6 ± 132,2 | 0,025 | 257375 | +249192 / −91817 | sim |

Consistência verificada em todas as execuções: tamanho final = inicial + adicionados − removidos.
