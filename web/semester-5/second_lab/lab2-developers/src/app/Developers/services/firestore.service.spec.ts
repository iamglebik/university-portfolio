import { Injectable, NgZone, inject } from '@angular/core';
import { initializeApp } from 'firebase/app';
import {
  getFirestore,
  collection,
  onSnapshot,
  doc,
  addDoc,
  updateDoc,
  deleteDoc
} from 'firebase/firestore';
import { Observable } from 'rxjs';
import { Developer } from '../developer.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class FirestoreService {

  private app = initializeApp(environment.firebase);
  private firestore = getFirestore(this.app);
  private collectionName = 'developers';
  private zone = inject(NgZone);  

  getDevelopers(): Observable<Developer[]> {
    return new Observable(subscriber => {
      const ref = collection(this.firestore, this.collectionName);
      const unsubscribe = onSnapshot(
        ref,
        snapshot => {
          const developers: Developer[] = snapshot.docs.map(doc => ({
            id: doc.id,
            ...doc.data()
          } as Developer));
          
          this.zone.run(() => {
            subscriber.next(developers);
          });
        },
        error => subscriber.error(error)
      );
      return () => unsubscribe();
    });
  }

  getDeveloper(id: string): Observable<Developer | undefined> {
    return new Observable(subscriber => {
      const ref = doc(this.firestore, `${this.collectionName}/${id}`);
      const unsubscribe = onSnapshot(
        ref,
        snapshot => {
          if (snapshot.exists()) {
            const developer = { id: snapshot.id, ...snapshot.data() } as Developer;
            this.zone.run(() => subscriber.next(developer));
          } else {
            this.zone.run(() => subscriber.next(undefined)); 
          }
        },
        error => subscriber.error(error)
      );
      return () => unsubscribe();
    });
  }

  async addDeveloper(developer: Developer): Promise<void> {
    const ref = collection(this.firestore, this.collectionName);
    const { id, ...data } = developer;
    await addDoc(ref, data);
  }

  async updateDeveloper(id: string, developer: Developer): Promise<void> {
    const ref = doc(this.firestore, `${this.collectionName}/${id}`);
    const { id: _, ...data } = developer;
    await updateDoc(ref, data);
  }

  async deleteDeveloper(id: string): Promise<void> {
    const ref = doc(this.firestore, `${this.collectionName}/${id}`);
    await deleteDoc(ref);
  }
}