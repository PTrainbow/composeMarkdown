package com.ptrain.markdown.demo

internal val sampleMarkdown = """
    # h1 Heading
    This is normal text. This is normal text. This is normal text. This is normal text. This is normal text. This is normal text. This is normal text. This is normal text.
    # h1 Heading
    ## h2 Heading
    ## h2 Heading
    This is normal text. This is normal text. This is normal text. This is normal text. This is normal text. This is normal text. This is normal text. This is normal text.
    ## h2 test
    ### h3 Heading
    #### h4 Heading
    ##### h5 Heading
    ###### h6 Heading
    **This is bold text**
    *This is italic text*
    ***This is bold and italic text***
    ~~Strikethrough~~

    <custom-card title="Custom Card">
    I am a custom view rendered from a top-level markdown node.
    </custom-card>

    ---

    ### Lists
    - Unordered 1 level:0
    - Unordered 2 level:0
        - Unordered 1 level:1
        - Unordered 2 level:1
        - Nested table and custom view:

            | nested header | nested body |
            |---|---|
            | nested `code` | <custom-button action="nested">Nested Button</custom-button> |

            <custom-card title="Nested Custom Card">
            I am a custom view inside a second-level list item.
            </custom-card>

    - [ ] Task undone
    - [x] Task done
    1. Ordered 1 level:0
    2. Ordered 2 level:0
        1. Ordered 1 level:1
        2. Ordered 2 level:1
     3. Ordered 2 level:1

    ---

    ### Blockquotes
    > This is blockquotes
    > Blockquotes can also be nested...
    > **bold tex in blockquotes**
    > Dorothy followed her through many of the beautiful rooms in her castle.
    >> The Witch bade her clean the pots and kettles and sweep the floor and keep the fire fed with wood.

    ---

    ### Links & Images
    [link text yjgdp](https://www.example.com) ![inlineImage](https://img.icons8.com/fluency/18/document.png) inline-doc-icon-demo

    ![image description1](https://gw.alipayobjects.com/zos/bmw-prod/4c49eb9a-88c1-4bd2-afa3-d3054331e983/kvgaht9k_w849_h375.png)

    ![image description2](https://gw.alipayobjects.com/zos/bmw-prod/79ea98f0-303b-4816-ba27-5638a04ca353/kvgahl7g_w849_h375.png)

    ---

    ### Table
    | header1 | header2 | header3 | header4 | header5 | header6 |
    |-------|-------|-------|-------|-------|-------|
    | content1 | **content2** | content3 | content4 | content5 | content6 |
    | content7 | content8 ![inlineImage](https://img.icons8.com/fluency/18/document.png) | `content9` | <custom-button action="detail">Open</custom-button> | content11 | content12 |
    | block image cell | ![table block image](https://gw.alipayobjects.com/zos/bmw-prod/4c49eb9a-88c1-4bd2-afa3-d3054331e983/kvgaht9k_w849_h375.png) | normal cell | **bold** | content | end |

    ---

    ### Code
    `inline code`

    ```python
    # Code block
    def hello_world():
     print(Hello, World!)
    ```

    ---

    ### Horizontal Rules

    ---

    This is normal text. This is normal text. This is normal text. This is normal text. This is normal text. This is normal text. This is normal text. This is normal text.
""".trimIndent()
