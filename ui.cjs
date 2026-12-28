const {JSDOM}=require('jsdom');
const assert=require('node:assert/strict');
(async()=>{
 const dom=await JSDOM.fromFile('docs/index.html',{runScripts:'dangerously',resources:'usable'});
 const w=dom.window,d=w.document;
 await new Promise(resolve=>w.addEventListener('load',resolve));
 const links=d.querySelectorAll('nav a');
 assert.equal(links.length,9);
 for(const a of links){
  w.location.hash=a.hash;
  w.onhashchange();
  const key=a.hash.slice(1);
  assert.ok(d.querySelector('#source').href.endsWith('/'+key+'.java'));
  for(const [i,b] of [...d.querySelectorAll('.row button')].entries()){
   b.click();
   const expected=w.eval('recordings')[key][i];
   assert.equal(d.querySelector('strong').textContent,expected.state);
   assert.equal(d.querySelectorAll('li').length,expected.trace.length);
   assert.equal(b.getAttribute('aria-pressed'),'true');
  }
 }
 dom.window.close();
 console.log('18 views verified');
})().catch(err=>{console.error(err);process.exitCode=1});
