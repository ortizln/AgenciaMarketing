import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { Subscription, interval } from 'rxjs';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit, OnDestroy {
  email = '';
  password = '';
  errorMessage = '';
  isLoading = false;
  currentSlide = 0;
  carouselSlides = [
    {
      id: 1,
      image: 'https://images.unsplash.com/photo-1497366216548-37526070297c?w=800',
      title: 'Gestiona tus proyectos',
      description: 'Organiza y controla todos tus proyectos en un solo lugar'
    },
    {
      id: 2,
      image: 'https://images.unsplash.com/photo-1551434678-e076c223a692?w=800',
      title: 'Equipo colaborativo',
      description: 'Trabaja en equipo con tus colegas de manera eficiente'
    },
    {
      id: 3,
      image: 'https://images.unsplash.com/photo-1460925895917-afdab827c52f?w=800',
      title: 'Análisis y reportes',
      description: 'Obtén métricas detalladas de tu agencia'
    }
  ];
  private carouselSubscription: Subscription | null = null;

  constructor(private authService: AuthService, private router: Router) {}

  ngOnInit() {
    if (this.authService.isAuthenticated()) {
      this.router.navigate(['/dashboard']);
    }
    this.startCarousel();
  }

  ngOnDestroy() {
    if (this.carouselSubscription) {
      this.carouselSubscription.unsubscribe();
    }
  }

  startCarousel() {
    this.carouselSubscription = interval(5000).subscribe(() => {
      this.currentSlide = (this.currentSlide + 1) % this.carouselSlides.length;
    });
  }

  goToSlide(index: number) {
    this.currentSlide = index;
  }

  login() {
    if (!this.email || !this.password) {
      this.errorMessage = 'Por favor ingresa tu correo y contraseña';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    this.authService.login(this.email, this.password).subscribe({
      next: (response) => {
        this.isLoading = false;
        localStorage.setItem('token', response.token);
        localStorage.setItem('user', JSON.stringify({ 
          nombre: response.nombre, 
          rol: response.rol 
        }));
        const role = response.rol || this.authService.getUserRole();
        if (role === 'CLIENTE') {
          this.router.navigate(['/portal']);
        } else {
          this.router.navigate(['/dashboard']);
        }
      },
      error: (error) => {
        this.isLoading = false;
        this.errorMessage = 'Credenciales inválidas. Por favor intenta de nuevo.';
        console.error('Login error:', error);
      }
    });
  }
}
