import re,sys
D=sys.argv[1]
want={
 "net.minecraft.client.gui.screens.recipebook.RecipeBookComponent":["recipeBookPage","magnifierIconPlacement","tabButtons","searchBox","book","time","ghostSlots"],
 "net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton":["tabInfo","selected"],
 "net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent":["slotSelectTime","ITEM_RENDER_SCALE"],
 "net.minecraft.client.gui.screens.inventory.AbstractContainerScreen":["quickCraftingType","quickCraftingButton","skipNextRelease","lastQuickMoved","lastClickSlot","doubleclick","extractSlotHighlightBack","SLOT_HIGHLIGHT_FRONT_SPRITE","SLOT_HIGHLIGHT_BACK_SPRITE"],
 "net.minecraft.client.renderer.block.BlockModelRenderState":["specialRenderer","specialRendererTransformation","transformation","tintLayers","renderType","modelParts"],
 "net.minecraft.client.gui.screens.recipebook.GhostSlots":["setInput","setResult"],
 "net.minecraft.client.gui.screens.recipebook.RecipeCollection":["selected","craftable"],
 "net.minecraft.client.gui.screens.recipebook.RecipeButton":["MORE_RECIPES_TOOLTIP","collection","animationTime","allRecipesHaveSameResultDisplay"],
 "net.minecraft.client.gui.components.EditBox":["highlightPos","maxLength","canLoseFocus"],
 "net.minecraft.client.gui.Hud":["overlayMessageTime"],
 "net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer":["modelSet","babyModelSet"],
 "net.minecraft.client.gui.GuiGraphicsExtractor":["guiSprites"],
 "net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent":["TABS","ONLY_CRAFTABLES_TOOLTIP","FILTER_BUTTON_SPRITES"],
}
prim={'int':'I','long':'J','float':'F','double':'D','boolean':'Z','byte':'B','short':'S','char':'C','void':'V'}
def erase(t):
    t=t.strip()
    arr=0
    while t.endswith('[]'): arr+=1; t=t[:-2]
    # strip generics
    depth=0;o=''
    for c in t:
        if c=='<': depth+=1
        elif c=='>': depth-=1
        elif depth==0: o+=c
    t=o.strip()
    if t.endswith('...'): arr+=1; t=t[:-3]
    if t in prim: d=prim[t]
    elif re.fullmatch(r'[A-Z]\w?',t) or t in('T','S','E','M','A','R','U','C','P'): d='Ljava/lang/Object;'
    else: d='L'+t.replace('.','/')+';'
    return '['*arr+d
def split_args(a):
    out=[];depth=0;cur=''
    for c in a:
        if c=='<':depth+=1
        if c=='>':depth-=1
        if c==',' and depth==0: out.append(cur);cur=''
        else: cur+=c
    if cur.strip(): out.append(cur)
    return out
text=open(D,errors='replace').read()
secs=re.split(r'^(=== (?:PRIVATE )?)',text,flags=re.M)
found={}
for i in range(1,len(secs)-1,2):
    s=secs[i+1]; priv='PRIVATE' in secs[i]
    head=s.split('\n',1)[0].split()[0] if s.strip() else ''
    if head in want and (head not in found or priv): found[head]=s
res=[]
for cls,names in want.items():
    s=found.get(cls)
    if not s: res.append(f"# MISSING SECTION {cls}"); continue
    path=cls.replace('.','/')
    for n in names:
        hit=False
        for line in s.split('\n'):
            line=line.strip()
            if not line.endswith(';') or 'class ' in line.split('(')[0]: continue
            if '(' in line:
                m=re.match(r'((?:\w+\s+)*)([\w<>\[\].,? $]+?)\s+(\w+)\((.*)\)(?: throws .*)?;',line)
                if not m or m.group(3)!=n: continue
                mods=m.group(1).split(); ret=m.group(2)
                args=''.join(erase(a) for a in split_args(m.group(4)))
                desc=f"({args}){erase(ret)}"
                kind='method'
            else:
                m=re.match(r'((?:\w+\s+)*)([\w<>\[\].,? $]+?)\s+(\w+);',line)
                if not m or m.group(3)!=n: continue
                mods=m.group(1).split(); desc=erase(m.group(2)); kind='field'
            if 'public' in mods: hit=True; break
            acc='accessible'
            res.append(f"{acc} {kind} {path} {n} {desc}")
            if 'private' in mods and kind=='method' : pass
            hit=True;break
        if not hit: res.append(f"# NOT FOUND {cls} {n}")
print('\n'.join(res))
