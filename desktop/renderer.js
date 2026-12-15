const API_KEY = 'AIzaSyChaz4oO-7xxSxrW4iMFWyqNd4zBdt-Z-8';
const $ = id => document.getElementById(id);
let mode = 'login', token = null, userName = '', lang = 'nl';
const challenges = [
  {title:'Wandel binnenshuis',desc:'Een rustig rondje door je huis'},
  {title:'Naar de voordeur',desc:'Oefen een korte wandeling'},
  {title:'Een rondje buiten',desc:'Ga veilig naar buiten'},
  {title:'Een langere wandeling',desc:'Zet de volgende stap'}
];
const copy = {
 nl:{tag:'Elke stap brengt je verder.',welcome:'Welkom bij Step by Step',intro:'Kleine stappen. Grote vooruitgang.',login:'Inloggen',register:'Account maken',name:'Naam',submitLogin:'Inloggen',submitRegister:'Account maken',hello:'FIJN DAT JE ER BENT',home:'Welkom terug!',sub:'Kies een uitdaging die bij je past.',progress:'Jouw voortgang',count:n=>n+' van 4 uitdagingen afgerond',challenges:'Kies je wandeluitdaging',done:'Afgerond',complete:'Voltooien',safety:'Wandel op je eigen tempo. Gebruik je rollator en vraag hulp als dat nodig is. Stop als je je niet goed voelt.',logout:'Uitloggen',bad:'Controleer je gegevens en probeer opnieuw.',verify:'Je e-mailadres is nog niet bevestigd. Controleer je inbox.',sent:'Account aangemaakt. We hebben een bevestigingsmail gestuurd. Bevestig je e-mailadres en log daarna in.',min:'Gebruik minimaal 6 tekens voor je wachtwoord.'},
 en:{tag:'Every step takes you further.',welcome:'Welcome to Step by Step',intro:'Small steps. Big progress.',login:'Log in',register:'Create account',name:'Name',submitLogin:'Log in',submitRegister:'Create account',hello:'GREAT TO HAVE YOU HERE',home:'Welcome back!',sub:'Choose a challenge that feels right for you.',progress:'Your progress',count:n=>n+' of 4 challenges completed',challenges:'Choose your walking challenge',done:'Completed',complete:'Complete',safety:'Walk at your own pace. Use your walking frame and ask for help if needed. Stop if you feel unwell.',logout:'Log out',bad:'Check your details and try again.',verify:'Your email is not verified yet. Please check your inbox.',sent:'Account created. We sent a verification email. Verify your email, then log in.',min:'Use at least 6 characters for your password.'}
};
const t=()=>copy[lang];
function renderText(){
 $('tagline').textContent=t().tag;$('welcome').textContent=t().welcome;$('intro').textContent=t().intro;
 $('loginTab').textContent=t().login;$('registerTab').textContent=t().register;$('nameLabel').firstChild.textContent=t().name;
 $('submit').textContent=mode==='login'?t().submitLogin:t().submitRegister;$('hello').textContent=t().hello;
 $('homeTitle').textContent=t().home;$('homeSub').textContent=t().sub;$('progressTitle').textContent=t().progress;
 $('challengesTitle').textContent=t().challenges;$('safety').textContent=t().safety;$('logout').textContent=t().logout;
 $('language').textContent=lang==='nl'?'English':'Nederlands';
}
function setMode(m){mode=m;$('loginTab').classList.toggle('active',m==='login');$('registerTab').classList.toggle('active',m==='register');$('nameLabel').classList.toggle('hidden',m==='login');$('password').autocomplete=m==='login'?'current-password':'new-password';$('message').textContent='';renderText();}
async function authRequest(endpoint,body){
 const res=await fetch('https://identitytoolkit.googleapis.com/v1/accounts:'+endpoint+'?key='+API_KEY,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(body)});
 const data=await res.json();if(!res.ok)throw new Error(data.error?.message||'AUTH_ERROR');return data;
}
function showMessage(msg,ok=false){$('message').style.color=ok?'#287342':'#a33';$('message').textContent=msg;}
$('loginTab').onclick=()=>setMode('login');$('registerTab').onclick=()=>setMode('register');
$('language').onclick=()=>{lang=lang==='nl'?'en':'nl';renderText();if(token)renderChallenges();};
$('submit').onclick=async()=>{
 const email=$('email').value.trim(),password=$('password').value,name=$('name').value.trim();
 if(password.length<6){showMessage(t().min);return;}
 $('submit').disabled=true;$('submit').textContent='...';
 try{
  if(mode==='register'){
   if(!name){showMessage(t().bad);return;}
   const result=await authRequest('signUp',{email,password,returnSecureToken:true});
   await authRequest('sendOobCode',{requestType:'VERIFY_EMAIL',idToken:result.idToken});
   await authRequest('delete',{idToken:result.idToken}).catch(()=>{});
   showMessage(t().sent,true);setMode('login');
  }else{
   const result=await authRequest('signInWithPassword',{email,password,returnSecureToken:true});
   const info=await authRequest('lookup',{idToken:result.idToken});
   if(!info.users?.[0]?.emailVerified){await authRequest('sendOobCode',{requestType:'VERIFY_EMAIL',idToken:result.idToken}).catch(()=>{});showMessage(t().verify);return;}
   token=result.idToken;userName=info.users[0].displayName||localStorage.getItem('stepName')||email.split('@')[0];
   localStorage.setItem('stepName',userName);$('auth').classList.add('hidden');$('home').classList.remove('hidden');renderChallenges();
  }
 }catch(e){showMessage(e.message==='EMAIL_EXISTS'?'Dit e-mailadres is al geregistreerd.':e.message==='INVALID_PASSWORD'||e.message==='EMAIL_NOT_FOUND'?t().bad:e.message);}
 finally{$('submit').disabled=false;renderText();}
};
function renderChallenges(){
 const done=JSON.parse(localStorage.getItem('stepDone')||'[]');$('homeTitle').textContent=(lang==='nl'?'Welkom, ':'Welcome, ')+userName+'!';
 $('progressCount').textContent=t().count(done.length);$('percent').textContent=Math.round(done.length/4*100)+'%';$('bar').style.width=(done.length/4*100)+'%';
 $('challenges').innerHTML='';
 challenges.forEach((c,i)=>{
  const card=document.createElement('article');card.className='challenge';
  const num=document.createElement('div');num.className='num';num.textContent=done.includes(i)?'✓':String(i+1);
  const content=document.createElement('div');const h=document.createElement('h3');h.textContent=lang==='nl'?c.title:['Walk indoors','Walk to the front door','A walk outside','A longer walk'][i];
  const p=document.createElement('p');p.textContent=lang==='nl'?c.desc:['A calm walk around your home','Practice a short walk','Go outside safely','Take the next step'][i];
  const b=document.createElement('button');b.textContent=done.includes(i)?t().done:t().complete;b.disabled=done.includes(i);
  b.onclick=()=>{const next=JSON.parse(localStorage.getItem('stepDone')||'[]');if(!next.includes(i))next.push(i);localStorage.setItem('stepDone',JSON.stringify(next));renderChallenges();};
  content.append(h,p,b);card.append(num,content);$('challenges').append(card);
 });
}
$('logout').onclick=()=>{token=null;$('home').classList.add('hidden');$('auth').classList.remove('hidden');$('password').value='';setMode('login');};
renderText();setMode('login');