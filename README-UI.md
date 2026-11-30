# FichaChef — Guia visual

Referência visual baseada na prévia do [design Restaurant Menu Dashboard no Figma](https://www.figma.com/make/qay6VUsqV6T2OEpVqyxZNv/Restaurant-Menu-Dashboard?t=NXRWeFxtEcSc7wKZ-1). Os valores abaixo foram observados nos estilos renderizados da prévia e servem como guia para implementar e manter a interface.

## Direção visual

Uma interface de gestão para cozinha com aparência acolhedora e organizada: fundos claros, superfícies brancas, texto verde-escuro e terracota para ações principais. Verde indica disponibilidade; âmbar e vermelho destacam situações que precisam de atenção.

## Cores

| Uso | Cor | Aplicação |
|---|---|---|
| Primária | `#B7563E` | Ações principais, como cadastrar e salvar |
| Primária em hover | `#9C442F` | Hover de botões primários |
| Primária suave | `#F8EEE8` | Fundos de ícones e destaques terracota |
| Texto principal | `#29332F` | Títulos, conteúdo e texto de formulários |
| Texto secundário | `#626D65` | Descrições, legendas e cabeçalhos de tabela |
| Texto auxiliar | `#7A827B` | Rodapé e informações de baixa ênfase |
| Fundo de superfície | `#FFFFFF` | Cartões, tabelas, campos e diálogos |
| Fundo de tabela | `#F8FAF7` | Cabeçalho das tabelas |
| Borda padrão | `#E0E5DF` | Campos e controles |
| Borda de cartão | `#E5E8E4` | Cartões e painéis |
| Fundo suave | `#F5F7F3` | Badges neutros e hover de ações secundárias |

### Cores de estado

| Estado | Fundo | Texto/ícone | Aplicação |
|---|---|---|---|
| Disponível / sucesso | `#EAF4ED` | `#34744D` | Receita disponível e estoque em dia |
| Atenção / estoque baixo | `#FCF3E1` | `#8A611E` | Insumo abaixo do nível esperado |
| Insuficiente / erro | `#FCEEEA` | `#B24E3C` | Receita sem estoque suficiente |

## Tipografia

- **Família:** DM Sans, com fallback `sans-serif`.
- **Título principal:** 30 px, peso 600, espaçamento entre letras de `-1 px`.
- **Título de seção:** 17 px, peso 600, espaçamento entre letras de `-0.3 px`.
- **Texto padrão:** 14 px, peso 400.
- **Botões:** 14 px, peso 500.
- **Cabeçalhos de tabela:** 12 px, geralmente em maiúsculas.
- **Texto auxiliar e badges:** 12 px.

Manter hierarquia clara: títulos em verde-escuro, explicações em cinza-esverdeado e valores importantes com peso maior, sem depender apenas de cor para comunicar estados.

## Formas e componentes

- **Botão primário:** fundo terracota, texto branco, raio de 8 px; usar `#9C442F` no hover.
- **Botão secundário:** fundo branco, borda neutra, raio de 8 px; hover com fundo `#F5F7F3`.
- **Campos e seletores:** altura aproximada de 44 px, borda de 1 px, raio de 8 px e foco destacado pela cor primária.
- **Cartões:** fundo branco, borda suave de 1 px, raio de 12 px e padding aproximado de 20 px.
- **Diálogos:** fundo branco, raio de 16 px e sombra elevada.
- **Badges:** raio de 6 px, texto compacto e combinação de fundo/texto semântico para o estado.
- **Tabelas:** cabeçalho em fundo `#F8FAF7`, texto auxiliar de 12 px e separadores discretos.
- **Ícones:** usar fundos suaves coerentes com a categoria do ícone; reservar terracota para ações e destaques.

## Espaçamento e layout

- **Grade base:** múltiplos de 4 px para margens, gaps e padding.
- **Área de conteúdo:** largura máxima de aproximadamente 1600 px.
- **Padding horizontal observado:** 20 px em telas pequenas, 36 px em telas médias e 48 px em telas grandes.
- **Padding vertical da página:** aproximadamente 28 px em telas pequenas e 40 px em telas grandes.
- Agrupar indicadores em cartões e separar visualmente o resumo, os filtros e a tabela.
- Em telas menores, preservar a navegação e permitir rolagem horizontal em tabelas largas.

## Padrões de tela

- **Cardápio:** título e ação de cadastro no topo; indicadores de resumo; atalhos de fichas; filtros e tabela de receitas.
- **Ingredientes:** resumo de ingredientes e estoque; filtros; tabela com unidade, quantidade e estado do estoque.
- **Cadastro/edição:** dividir formulários em seções numeradas, apresentar rótulos explícitos e manter ações no final do formulário.
- **Histórico:** seguir os mesmos padrões de tabela, filtros e hierarquia tipográfica das outras áreas.

## Consistência e acessibilidade

- Reutilizar os mesmos tokens de cor, raio e tipografia entre Cardápio, Ingredientes e Histórico.
- Reservar a cor primária para ações principais; evitar usá-la em excesso em elementos informativos.
- Exibir texto junto das cores de estado (por exemplo, “Disponível” e “Estoque baixo”).
- Preservar foco visível, rótulos associados aos campos e contraste legível.
- Em telas pequenas, reorganizar cartões e filtros sem esconder ações essenciais.

