import numpy as np
import matplotlib.pyplot as plt

def f1(x):
    return x**3 * np.sin(2*x)

def f1_second_derivative(x):
    return (6*x - 4*x**3) * np.sin(2*x) + 12*x**2 * np.cos(2*x)

def f2(x):
    return np.abs(x) - 1

def f2_second_derivative_numeric(x, h=1e-5):
    return 0.0

class CubicSpline:
    def __init__(self, x_nodes, y_nodes, f_second_deriv_at_a, f_second_deriv_at_b):
        self.x = np.array(x_nodes, dtype=float)
        self.y = np.array(y_nodes, dtype=float)
        self.n = len(self.x) - 1
        self.h = (self.x[-1] - self.x[0]) / self.n
        self.M = self._solve_tridiagonal(f_second_deriv_at_a, f_second_deriv_at_b)
    
    def _solve_tridiagonal(self, M0, MN):
        n = self.n
        h = self.h
        N = n + 1
        
        A = np.zeros(N)
        B = np.zeros(N)
        C = np.zeros(N)
        D = np.zeros(N)
        
        A[0] = 0
        B[0] = 1
        C[0] = 0
        D[0] = M0
        
        for i in range(1, n):
            A[i] = 1
            B[i] = 4
            C[i] = 1
            D[i] = (6.0 / h**2) * (self.y[i+1] - 2*self.y[i] + self.y[i-1])
        
        A[n] = 0
        B[n] = 1
        C[n] = 0
        D[n] = MN
        
        xi = np.zeros(N)
        eta = np.zeros(N)
        
        xi[0] = -C[0] / B[0]
        eta[0] = D[0] / B[0]
        
        for i in range(1, N):
            denom = B[i] + A[i] * xi[i-1]
            xi[i] = -C[i] / denom
            eta[i] = (D[i] - A[i] * eta[i-1]) / denom
        
        M = np.zeros(N)
        M[N-1] = eta[N-1]
        for i in range(N-2, -1, -1):
            M[i] = xi[i] * M[i+1] + eta[i]
        
        return M
    
    def __call__(self, x_eval):
        x_eval = np.array(x_eval, dtype=float)
        result = np.zeros_like(x_eval)
        
        for j, x in enumerate(x_eval):
            if x <= self.x[0]:
                i = 0
            elif x >= self.x[-1]:
                i = self.n - 1
            else:
                i = np.searchsorted(self.x, x) - 1
                i = max(0, min(i, self.n - 1))
            
            xi = self.x[i]
            xi1 = self.x[i+1]
            hi = self.h
            
            Mi = self.M[i]
            Mi1 = self.M[i+1]
            yi = self.y[i]
            yi1 = self.y[i+1]
            
            result[j] = (Mi * (xi1 - x)**3 / (6*hi) + 
                        Mi1 * (x - xi)**3 / (6*hi) + 
                        (yi - Mi*hi**2/6) * (xi1 - x)/hi + 
                        (yi1 - Mi1*hi**2/6) * (x - xi)/hi)
        
        return result

def compute_error(spline, f, a, b, num_points=500):
    x_test = np.linspace(a, b, num_points + 1)
    y_true = f(x_test)
    y_spline = spline(x_test)
    return np.max(np.abs(y_true - y_spline))

def run_experiment_for_function(f, f_second_deriv, a, b, func_name, N_fixed=15):
    print(f"\n{'='*60}")
    print(f"Исследование функции: {func_name}")
    print(f"{'='*60}")
    
    print(f"\n--- Эксперимент 1: Визуализация при N = {N_fixed} ---")
    
    x_nodes = np.linspace(a, b, N_fixed + 1)
    y_nodes = f(x_nodes)
    
    f_d2_a = f_second_deriv(a)
    f_d2_b = f_second_deriv(b)
    
    spline = CubicSpline(x_nodes, y_nodes, f_d2_a, f_d2_b)
    
    error = compute_error(spline, f, a, b)
    print(f"Норма погрешности ||rn|| = {error:.6e}")
    
    x_plot = np.linspace(a, b, 500)
    y_true = f(x_plot)
    y_spline = spline(x_plot)
    
    plt.figure(figsize=(12, 6))
    plt.plot(x_plot, y_true, 'b-', linewidth=2, label=f'f(x) = {func_name}')
    plt.plot(x_plot, y_spline, 'r--', linewidth=2, label='Сплайн S₃(x)')
    plt.plot(x_nodes, y_nodes, 'ko', markersize=6, label='Узлы интерполяции')
    plt.xlabel('x')
    plt.ylabel('y')
    plt.title(f'{func_name}: f(x) и интерполяционный сплайн при N = {N_fixed}')
    plt.legend()
    plt.grid(True, alpha=0.3)
    plt.show()
    
    print(f"\n--- Эксперимент 2: Исследование сходимости ---")
    
    N_values = range(5, 101, 5)
    errors = []
    
    for N in N_values:
        x_nodes = np.linspace(a, b, N + 1)
        y_nodes = f(x_nodes)
        spline = CubicSpline(x_nodes, y_nodes, f_second_deriv(a), f_second_deriv(b))
        error = compute_error(spline, f, a, b)
        errors.append(error)
        if N % 20 == 0:
            print(f"N = {N:3d}, погрешность = {error:.6e}")
    
    plt.figure(figsize=(12, 6))
    
    plt.subplot(1, 2, 1)
    plt.plot(N_values, errors, 'bo', markersize=4) 
    plt.xlabel('N')
    plt.ylabel('||rn||')
    plt.title(f'{func_name}: Сходимость (обычный масштаб)')
    plt.grid(True, alpha=0.3)

    plt.subplot(1, 2, 2)
    plt.loglog(N_values, errors, 'ro', markersize=4) 
    plt.xlabel('N (логарифм. шкала)')
    plt.ylabel('||rn|| (логарифм. шкала)')
    plt.title(f'{func_name}: Сходимость (log-log масштаб)')
    plt.grid(True, alpha=0.3, which='both')
    
    plt.tight_layout()
    plt.show()
    
    return N_values, errors

def main():
    a, b = -2.0, 2.0
    
    print("\n" + "="*60)
    print("НАЧАЛО ЭКСПЕРИМЕНТА ДЛЯ f₁(x) = x³·sin(2x)")
    print("="*60)
    
    N1, errors1 = run_experiment_for_function(
        f=f1,
        f_second_deriv=f1_second_derivative,
        a=a, b=b,
        func_name="x³·sin(2x)",
        N_fixed=15
    )
    
    print("\n" + "="*60)
    print("НАЧАЛО ЭКСПЕРИМЕНТА ДЛЯ f₂(x) = |x| - 1")
    print("="*60)
    print("ПРИМЕЧАНИЕ: Функция имеет разрыв производной в точке x=0")
    
    N2, errors2 = run_experiment_for_function(
        f=f2,
        f_second_deriv=f2_second_derivative_numeric,
        a=a, b=b,
        func_name="|x| - 1",
        N_fixed=15
    )
    
    print("\n" + "="*60)
    print("ВЫВОДЫ О СХОДИМОСТИ")
    print("="*60)
    
    def estimate_convergence_order(N_vals, err_vals):
        if len(N_vals) < 4:
            return 0
        N_last = N_vals[-4:]
        err_last = err_vals[-4:]
        
        logN = np.log(1.0 / np.array(N_last))
        logE = np.log(err_last)
        
        p, _ = np.polyfit(logN, logE, 1)
        return -p
    
    p1 = estimate_convergence_order(N1, errors1)
    p2 = estimate_convergence_order(N2, errors2)
    
    print(f"\nДля гладкой функции f₁(x) = x³·sin(2x):")
    print(f"  Оценка порядка сходимости: p ≈ {p1:.2f}")
    
    print(f"\nДля функции с изломом f₂(x) = |x| - 1:")
    print(f"  Оценка порядка сходимости: p ≈ {p2:.2f}")
    
    print("\n" + "="*60)
    print("ВЫВОД:")
    print("Скорость сходимости интерполяционного кубического сплайна")
    print("существенно зависит от гладкости интерполируемой функции.")
    print("Для гладких функций сходимость имеет порядок O(h⁴),")
    print("для функций с разрывами производных порядок сходимости снижается.")

if __name__ == "__main__":
    main()