#!/usr/bin/env python3
"""Generate bilingual profiles with independent Caps Lock and Ctrl restore shortcuts."""
import ast
import re
from pathlib import Path

root = Path(__file__).resolve().parent
def parse(name):
    text=(root/'layouts'/name).read_text()
    result={}
    for key,body in re.findall(r'key ([A-Z0-9_]+) \{([^}]+)\}',text):
        values={}
        for props,value in re.findall(r"([a-z+, ]+):\s*('(?:\\.|[^'])+')",body):
            for prop in props.strip().split(','):
                values[prop.strip()]=value
        if 'base' in values:
            result[key]=values
    return result

en=parse('english.kcm');th=parse('thai.kcm')
header='''# Derived from Android Open Source Project English US and Thai keyboard maps.
# Copyright (C) 2012 and 2010 The Android Open Source Project
# Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
# Modified: Scroll Lock selects Thai; Ctrl restores the selected switch key's original action.

type OVERLAY

'''
assert len(en)>=45, len(en)
for filename,extra in [('bilingual',None),('bilingual_esc',1)]:
    out=[header]
    if extra is None:
        out.append('map key 58 SCROLL_LOCK\nmap key 1 ESCAPE\nmap key 41 GRAVE\n\n')
    else:
        # Use a separate native lock state for language so Caps Lock keeps its normal role.
        out.append('map key 58 CAPS_LOCK\nmap key '+str(extra)+' SCROLL_LOCK\nmap key 41 GRAVE\n\n')
    for key,e in en.items():
        t=th.get(key,e)
        base=e['base'];shift=e.get('shift',base)
        thai=t['base'];thai_shift=t.get('shift',thai)
        letter=ast.literal_eval(base)
        is_letter=len(letter)==1 and 'a'<=letter<='z'
        caps=repr(letter.upper()) if is_letter else base
        shift_caps=base if is_letter else shift
        states=[('base',base),('shift',shift),('capslock',caps),('shift+capslock',shift_caps),
                ('scrolllock',thai),('shift+scrolllock',thai_shift),
                ('capslock+scrolllock',thai),('shift+capslock+scrolllock',thai_shift)]
        out.append('key '+key+' {\n    label: '+e.get('label',base)+'\n'
                   +''.join('    '+mods+': '+value+'\n' for mods,value in states)+'}\n\n')
    # Ctrl is consumed by replacement before the native lock state is updated.
    # A plain press still toggles only the language layer.
    original='CAPS_LOCK' if extra is None else 'ESCAPE'
    out.append('key SCROLL_LOCK {\n    base: none\n    ctrl: replace '+original+'\n}\n\n')
    # Keep stock Escape fallback actions, also used after Ctrl+Esc replacement.
    # The label is a nonprinting marker for detecting the selected profile.
    marker="    label: '\\u21c4'\n" if extra==1 else ''
    out.append('key ESCAPE {\n'+marker+'    base: fallback BACK\n    alt, meta: fallback HOME\n    ctrl: fallback MENU\n}\n\n')
    # Ctrl+Space must not leave the selected profile through Huawei's automatic layout.
    out.append("key SPACE {\n    label: ' '\n    base: ' '\n    ctrl: replace FUNCTION\n}\n\nkey FUNCTION {\n    base: none\n}\n")
    (root/'res/raw'/(filename+'.kcm')).write_text(''.join(out))
print('Generated 2 profiles with',len(en),'bilingual key definitions each')
