import { CARS, STORAGE_KEY, today, addDays, vehicle, quote, available, reserve, cancel, normalizeStored, filterCars } from './rental.mjs';
const $=id=>document.getElementById(id);
const elements=Object.fromEntries(['pickup','return','search','type','date-status','fleet-count','fleet-grid','selected-card','confirm','reserve','booking-status','reservations-list','reservation-status','reservation-count','nav-count','reset'].map(id=>[id,$(id)]));
const currency=new Intl.NumberFormat('en-BD',{style:'currency',currency:'BDT',minimumFractionDigits:0,maximumFractionDigits:0});
const money=value=>currency.format(value);
let reservations=[],selectedId=null;
let storageAvailable=true;
function node(tag,cls,text){const el=document.createElement(tag);if(cls)el.className=cls;if(text!==undefined)el.textContent=text;return el}
function status(el,text,error=false){el.textContent=text;el.classList.toggle('error',error)}
function readStorage(){
  try { const raw=localStorage.getItem(STORAGE_KEY); if(raw)reservations=normalizeStored(JSON.parse(raw)); }
  catch { reservations=[];storageAvailable=false; }
}
function writeStorage(){
  try{localStorage.setItem(STORAGE_KEY,JSON.stringify(reservations));storageAvailable=true}
  catch{storageAvailable=false}
}
function syncDates(){
  const pickup=elements.pickup.value;
  try{elements.return.min=addDays(pickup,1)}catch{elements.return.min=addDays(today(),1)}
  elements.pickup.min=today();
}
function dates(){return {start:elements.pickup.value,end:elements.return.value}}
function currentQuote(id){const {start,end}=dates();return quote(id,start,end,today())}
function currentAvailability(id){const {start,end}=dates();return available(reservations,id,start,end)}
function artwork(car){
  const wrapper=node('div','vehicle-art '+car.tone);
  wrapper.append(node('span','vehicle-id',car.id));
  const ns='http://www.w3.org/2000/svg';
  const svg=document.createElementNS(ns,'svg');svg.setAttribute('viewBox','0 0 260 125');svg.setAttribute('aria-hidden','true');
  const add=(tag,attrs)=>{const e=document.createElementNS(ns,tag);for(const [k,v] of Object.entries(attrs))e.setAttribute(k,v);svg.append(e);return e};
  add('ellipse',{cx:130,cy:106,rx:100,ry:8,fill:'#aac6d0',opacity:'.6'});
  add('path',{d:'M31 68 54 65 80 30Q87 23 99 23H157Q170 23 181 34L207 65 224 70Q238 76 238 92V103H22V85Q22 73 31 68Z',fill:'currentColor'});
  add('path',{d:'M66 63 88 34H125V63ZM133 63V34H154Q164 34 172 43L187 63Z',fill:'#d5f1f1',stroke:'#244759','stroke-width':2});
  add('path',{d:'M129 65V98M31 82H51M211 82H230',fill:'none',stroke:'#a0d4d6','stroke-width':4,'stroke-linecap':'round'});
  for(const cx of [69,191]){add('circle',{cx,cy:101,r:18,fill:'#162d41'});add('circle',{cx,cy:101,r:8,fill:'#e2eff2'})}
  wrapper.append(svg);return wrapper;
}
function choose(car){
  selectedId=car.id;elements.confirm.checked=false;status(elements['booking-status'],'');
  renderSummary();
  $('booking').scrollIntoView({behavior:matchMedia('(prefers-reduced-motion: reduce)').matches?'auto':'smooth',block:'start'});
  $('booking-heading').setAttribute('tabindex','-1');$('booking-heading').focus({preventScroll:true});
}
function card(car){
  const article=node('article','vehicle-card');article.dataset.car=car.id;
  const body=node('div','card-body'),top=node('div','card-top'),badge=node('span','availability neutral','Select dates');
  top.append(node('span','card-type',car.type+' · '+car.seats+' seats'),badge);
  const name=node('h3','',car.name),price=node('div','car-price',money(car.rate));
  price.append(node('small','',' / day'));
  const estimate=node('p','estimated','Choose dates to calculate the total.');
  const select=node('button','button primary','Select & reserve');select.type='button';select.setAttribute('aria-label','Select '+car.name);
  try{
    const q=currentQuote(car.id),yes=currentAvailability(car.id);
    badge.className='availability'+(yes?'':' unavailable');badge.textContent=yes?'Available':'Unavailable';
    estimate.textContent=q.days+' day'+(q.days===1?'':'s')+' · '+money(q.total)+' estimated';
    select.disabled=!yes;select.textContent=yes?'Select & reserve':'Unavailable for dates';
  }catch{select.disabled=true}
  select.addEventListener('click',()=>choose(car));
  body.append(top,name,price,estimate,select);article.append(artwork(car),body);return article;
}
function renderFleet(){
  const cars=filterCars(elements.search.value,elements.type.value);
  elements['fleet-count'].textContent=cars.length+' of '+CARS.length+' vehicles';
  try{const {start,end}=dates();quote('C01',start,end,today());status(elements['date-status'],'Valid dates. Availability reflects demo reservations in this browser.')}
  catch(e){status(elements['date-status'],e.message,true)}
  elements['fleet-grid'].replaceChildren(...cars.map(card));
  if(!cars.length)elements['fleet-grid'].append(node('p','empty','No vehicles match your filters.'));
}
function line(label,value,total=false){const row=node('div',total?'total':'');row.append(node('span','',label),node('strong','',value));return row}
function renderSummary(){
  const panel=elements['selected-card'];panel.replaceChildren();elements.reserve.disabled=true;
  if(!selectedId){panel.append(node('span','soft-badge','No vehicle selected'),node('h3','','Pick a vehicle from the catalog'),node('p','','Your selected model, rental dates and estimated cost will appear here.'));return}
  const car=vehicle(selectedId), {start,end}=dates();
  panel.append(node('span','soft-badge',car.id+' · '+car.type),node('h3','',car.name),node('p','',car.seats+' seats · '+money(car.rate)+' per day'));
  const lines=node('div','summary-lines');
  try{
    const q=currentQuote(car.id),yes=currentAvailability(car.id);
    lines.append(line('Pickup',start),line('Return (exclusive)',end),line('Rental days',String(q.days)),line('Daily rate',money(car.rate)),line('Estimated total',money(q.total),true));
    panel.append(lines,node('p',yes?'status':'status error',yes?'Available for selected dates.':'This vehicle is unavailable for those dates.'));
    elements.reserve.disabled=!(yes&&elements.confirm.checked);
  }catch(e){panel.append(node('p','status error',e.message))}
}
function renderReservations(){
  const list=elements['reservations-list'];list.replaceChildren();
  const active=reservations.filter(r=>r.status==='CONFIRMED').length;
  elements['reservation-count'].textContent=String(reservations.length);
  elements['nav-count'].textContent=String(active);
  if(!reservations.length){list.append(node('p','empty','No demo reservations yet. Select a vehicle to get started.'));return}
  for(const r of [...reservations].reverse()){
    const row=node('article','reservation');row.dataset.reservationId=r.id;
    const name=node('div');name.append(node('h3','',vehicle(r.carId).name),node('p','','Reference: '+r.id.slice(0,13)));
    const datesCell=node('div');datesCell.append(node('strong','',r.start+' → '+r.end),node('p','',r.days+' day'+(r.days===1?'':'s')));
    const amount=node('div');amount.append(node('strong','',money(r.total)),node('span','state'+(r.status==='CANCELLED'?' cancelled':''),r.status==='CONFIRMED'?'Confirmed':'Cancelled'));
    const c=node('button','cancel','Cancel reservation');c.type='button';c.disabled=r.status!=='CONFIRMED';
    c.setAttribute('aria-label','Cancel '+vehicle(r.carId).name+' reservation '+r.id.slice(0,13));
    c.addEventListener('click',()=>{try{reservations=cancel(reservations,r.id);writeStorage();status(elements['reservation-status'],'Demo reservation cancelled. The vehicle is available again for those dates.'+(!storageAvailable?' Browser storage unavailable; changes are temporary.':''));renderAll()}catch(e){status(elements['reservation-status'],e.message,true)}});
    row.append(name,datesCell,amount,c);list.append(row);
  }
}
function renderAll(){renderFleet();renderSummary();renderReservations()}
function dateChanged(){syncDates();elements.confirm.checked=false;status(elements['booking-status'],'');renderFleet();renderSummary()}
function bookingId(){const bytes=new Uint8Array(16);crypto.getRandomValues(bytes);return 'demo-'+Array.from(bytes,b=>b.toString(16).padStart(2,'0')).join('')}
readStorage();
elements.pickup.value=today();elements.return.value=addDays(today(),1);syncDates();
for(const input of [elements.pickup,elements.return])input.addEventListener('change',dateChanged);
elements.search.addEventListener('input',renderFleet);elements.type.addEventListener('change',renderFleet);
elements.confirm.addEventListener('change',renderSummary);
elements.reserve.addEventListener('click',()=>{
  if(!selectedId)return;
  try{
    if(reservations.length>=200)throw Error('Demo history is full. Reset the demo to start again.');
    const {start,end}=dates(),result=reserve(reservations,{id:bookingId(),carId:selectedId,start,end,confirmed:elements.confirm.checked},today());
    reservations=result.reservations;writeStorage();elements.confirm.checked=false;
    status(elements['booking-status'],'Demo reservation confirmed. No payment was processed.'+(!storageAvailable?' Browser storage unavailable; this booking is temporary.':''));
    status(elements['reservation-status'],'New demo reservation added.');renderAll();
  }catch(e){status(elements['booking-status'],e.message,true)}
});
elements.reset.addEventListener('click',()=>{
  if(!window.confirm('Reset all synthetic reservations stored in this browser?'))return;
  reservations=[];selectedId=null;elements.confirm.checked=false;
  try{localStorage.removeItem(STORAGE_KEY);storageAvailable=true}catch{storageAvailable=false}
  status(elements['booking-status'],'');status(elements['reservation-status'],'Demo reset. No external records were changed.');renderAll();
});
renderAll();
if(!storageAvailable)status(elements['reservation-status'],'Saved demo data could not be read; new reservations are temporary until local storage is available.',true);
