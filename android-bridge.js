// Android adaptation for arisqz/PS5-GameLauncher. No network or verification.
(() => {
 const native=window.BoraAndroid; if(!native)return;
 const read=(key,fallback)=>{try{return JSON.parse(localStorage.getItem(key))??fallback}catch{return fallback}};
 const save=(key,value)=>{try{localStorage.setItem(key,JSON.stringify(value))}catch{}};
 let settings={setupDone:true,introSeen:999999,coldBoot:false,welcomeScreen:true,profileName:'Player',profileId:'p1',avatar:0,language:'en',background:'animated',ambient:false,themeMusic:false,controllerPassthrough:false,homeCount:12,uiScale:100, ...read('bora.settings',{})};
 let overrides=read('bora.games',{}), games=[];
 const handlers=new Map();
 const emit=(key,val)=>{for(const fn of handlers.get(key)||[])try{fn(val)}catch(e){console.error(e)}};
 const info={platform:'android',version:'0.1',appVersion:'0.1',autostart:false,sgdb:false};
 function refresh(){games=JSON.parse(native.listApps()).map(g=>({...g,source:'manual',installed:true,category:'game',art:{icon:'icon.png'},launch:{target:g.id},...overrides[g.id],id:g.id}));emit('library:changed',games);return games;}
 window.BoraRefresh=refresh;
 const methods={
  on:(event,cb)=>{if(!handlers.has(event))handlers.set(event,new Set());handlers.get(event).add(cb);return()=>handlers.get(event)?.delete(cb)},
  getState:async()=>({settings,games:refresh(),info,running:[],window:{fullscreen:true,focused:true}}),getInfo:async()=>info,
  setSettings:async(p)=>{settings={...settings,...p};save('bora.settings',settings);emit('settings:changed',settings);return settings},
  scan:async()=>refresh(),refreshAll:async()=>refresh(),
  updateGame:async(id,patch)=>{overrides[id]={...overrides[id],...patch};save('bora.games',overrides);refresh();return games.find(g=>g.id===id)},
  removeGame:async(id)=>methods.updateGame(id,{hidden:true}),resetLibrary:async()=>{overrides={};save('bora.games',{});return refresh()},restoreExcluded:async()=>{overrides={};save('bora.games',{});return refresh()},
  launch:async(id)=>{if(!native.launchApp(id))throw Error('App not installed');await methods.updateGame(id,{lastPlayed:Date.now()});setTimeout(()=>emit('game:started',{id}),100);return {continued:true}},
  continueGame:async(id)=>methods.launch(id),gamesRunning:async()=>[],
  pathForFile:()=>null,
  power:async()=>{throw Error('Android does not allow PC power commands')},
  windowAction:async(a)=>{if(a==='close'||a==='exit')native.exit();else if(a==='minimize')native.minimize();return false},
  sysAvailable:async()=>false,mediaPlaying:async()=>false,media:async()=>null,passthroughStatus:async()=>({enabled:false}),
  downloadsState:async()=>({items:[]}),captureList:async()=>[],captureLast:async()=>null,captureState:async()=>({}),
  soundPacks:async()=>[],browseSoundPacks:async()=>[],discordState:async()=>({connected:false}),steamFriends:async()=>({friends:[]}),
  updateState:async()=>({available:false}),emulatorsInfo:async()=>[],storageInfo:async()=>({}),
  fsList:async()=>[],fsPlaces:async()=>[],storeFeatured:async()=>[],storeItems:async()=>[],storeTags:async()=>[],storeSearch:async()=>[],searchSteam:async()=>[],
  getVolume:async()=>({volume:50,muted:false}),audioOutputs:async()=>[],audioInputs:async()=>[],btState:async()=>({available:false,devices:[]}),
  pickProfileImage:async()=>null,removeProfileImage:async()=>false
 };
 // Resolve unported optional Windows calls without touching the OS. Explicitly reject unsupported mutators.
 const unsupported=/^(set|add|install|download|open|close|custom|pick|fsMkdir|fsOpen|fsShow|import|remove|updateInstall|power)/;
 window.api=new Proxy(methods,{get(obj,key){if(typeof key!=='string'||key==='then')return undefined;if(key in obj)return obj[key];return async()=>{if(unsupported.test(key))throw Error('Not supported on Android');return null}}});
 window.appUrl=url=>{const m=typeof url==='string'&&url.match(/^app:\/\/art\/([^/]+)\/icon\.png/);return m?'https://launcher.android.local/icons/'+encodeURIComponent(decodeURIComponent(m[1]).replace(/_/g,'.'))+'.png':url};
 window.appFallbackUrl=()=>null;
})();
