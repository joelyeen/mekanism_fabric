import zipfile,os,time,sys
t=time.time();z=zipfile.ZipFile('_to_delete/update30.zip');n=0
for i in z.infolist():
    if i.is_dir():continue
    if time.time()-t>130:print('PARTIAL',n);sys.exit()
    z.extract(i);n+=1
print('DONE',n)
