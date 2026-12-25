import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, firstValueFrom, switchMap, take } from 'rxjs';
import { Developer } from '../developer.model';
import { AuthService } from '../../auth/auth.service';

@Injectable({
  providedIn: 'root'
})
export class FirestoreService {

  private baseUrl = 'http://localhost:8082/DemoSpring/api/developers';

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  private withAuthHeaders<T>(call: (headers: HttpHeaders) => Observable<T>): Observable<T> {
    return this.authService.getToken().pipe(
      take(1),
      switchMap((token) => {
        const headers = new HttpHeaders({
          Authorization: 'Bearer ' + token
        });
        return call(headers);
      })
    );
  }

  getDevelopers(): Observable<Developer[]> {
    return this.withAuthHeaders((headers) =>
      this.http.get<Developer[]>(this.baseUrl, { headers })
    );
  }

  getDeveloper(id: string): Observable<Developer | undefined> {
    return this.withAuthHeaders((headers) =>
      this.http.get<Developer>(`${this.baseUrl}/${id}`, { headers })
    );
  }

  async addDeveloper(developer: Developer): Promise<void> {
    await firstValueFrom(
      this.withAuthHeaders((headers) =>
        this.http.post<Developer>(this.baseUrl, developer, { headers })
      )
    );
  }

  async updateDeveloper(id: string, developer: Developer): Promise<void> {
    await firstValueFrom(
      this.withAuthHeaders((headers) =>
        this.http.put<Developer>(`${this.baseUrl}/${id}`, developer, { headers })
      )
    );
  }

  async deleteDeveloper(id: string): Promise<void> {
    await firstValueFrom(
      this.withAuthHeaders((headers) =>
        this.http.delete<void>(`${this.baseUrl}/${id}`, { headers })
      )
    );
  }
}
