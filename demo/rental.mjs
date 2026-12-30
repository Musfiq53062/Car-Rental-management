/* Pure browser simulation of the desktop catalogue and booking constraints. */
export const CARS = Object.freeze([
  {id:'C01',name:'City Compact',type:'Hatchback',seats:4,rate:2200,tone:'blue'},
  {id:'C02',name:'Comfort Sedan',type:'Sedan',seats:5,rate:3000,tone:'teal'},
  {id:'C03',name:'Urban Crossover',type:'Crossover',seats:5,rate:3500,tone:'navy'},
  {id:'C04',name:'Family Van',type:'MPV',seats:7,rate:4200,tone:'blue'},
  {id:'C05',name:'Touring SUV',type:'SUV',seats:5,rate:4800,tone:'teal'},
  {id:'C06',name:'Premium SUV',type:'SUV',seats:7,rate:5500,tone:'navy'}
].map(Object.freeze));
export const STORAGE_KEY='car-rental-demo:v1';
const DAY=86_400_000;
export function today(now=new Date()) {
  return [now.getFullYear(),String(now.getMonth()+1).padStart(2,'0'),String(now.getDate()).padStart(2,'0')].join('-');
}
export function parseDay(iso){
  if(typeof iso!=='string'||!/^\d{4}-\d{2}-\d{2}$/.test(iso))throw Error('Enter a valid pickup and return date.');
  const ms=Date.parse(iso+'T00:00:00Z');
  if(!Number.isFinite(ms)||new Date(ms).toISOString().slice(0,10)!==iso)throw Error('Enter a valid calendar date.');
  return ms/DAY;
}
export function addDays(date,n){return new Date((parseDay(date)+n)*DAY).toISOString().slice(0,10)}
export function vehicle(id){const car=CARS.find(c=>c.id===id);if(!car)throw Error('Unknown vehicle.');return car}
export function quote(id,start,end,now=today()){
  const car=vehicle(id), a=parseDay(start),b=parseDay(end),limit=parseDay(now);
  if(a<limit)throw Error('Pickup must be today or a future date.');
  if(b<=a)throw Error('Return must be later than pickup.');
  if(b-a>30)throw Error('Select a rental of no more than 30 days.');
  return {days:b-a,total:car.rate*(b-a),dailyRate:car.rate};
}
export function available(reservations,id,start,end){
  vehicle(id); const a=parseDay(start),b=parseDay(end);
  if(b<=a)throw Error('Return must be later than pickup.');
  return !reservations.some(r=>r.carId===id&&r.status==='CONFIRMED'&&parseDay(r.start)<b&&a<parseDay(r.end));
}
export function reserve(reservations,{id,carId,start,end,confirmed},now=today()){
  if(!confirmed)throw Error('Confirm the simulated booking before reserving.');
  if(typeof id!=='string'||!/^demo-[a-zA-Z0-9-]{8,80}$/.test(id)||reservations.some(r=>r.id===id))throw Error('Invalid or duplicate demo reservation ID.');
  const {days,total}=quote(carId,start,end,now);
  if(!available(reservations,carId,start,end))throw Error('Vehicle already reserved for those dates.');
  const booking={id,carId,start,end,days,total,status:'CONFIRMED'};
  return {booking,reservations:[...reservations,booking]};
}
export function cancel(reservations,id){
  const target=reservations.find(r=>r.id===id);
  if(!target)throw Error('Reservation not found.');
  if(target.status!=='CONFIRMED')throw Error('Reservation already cancelled.');
  return reservations.map(r=>r.id===id?{...r,status:'CANCELLED'}:r);
}
export function normalizeStored(raw){
  if(!Array.isArray(raw)||raw.length>200)throw Error('Invalid local demo data.');
  const clean=[];
  for(const r of raw){
    if(!r||typeof r.id!=='string'||!/^demo-[a-zA-Z0-9-]{8,80}$/.test(r.id)||clean.some(x=>x.id===r.id))throw Error('Invalid reservation ID.');
    const car=vehicle(r.carId),days=parseDay(r.end)-parseDay(r.start);
    if(days<1||days>30||r.days!==days||r.total!==car.rate*days||!['CONFIRMED','CANCELLED'].includes(r.status))throw Error('Invalid reservation record.');
    if(r.status==='CONFIRMED'&&!available(clean,r.carId,r.start,r.end))throw Error('Overlapping stored demo records.');
    clean.push({id:r.id,carId:r.carId,start:r.start,end:r.end,days,total:r.total,status:r.status});
  }
  return clean;
}
export function filterCars(query='',type='all'){
  const q=String(query).trim().toLowerCase();
  return CARS.filter(c=>(type==='all'||c.type===type)&&[c.name,c.type,c.id,String(c.seats)].join(' ').toLowerCase().includes(q));
}
