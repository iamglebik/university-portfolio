.386
PUBLIC _func1
PUBLIC _func2@12
PUBLIC @func3@12
.model flat
.data
.code
_func1 proc
push ebp
mov ebp, esp
mov eax, [ebp + 8]
sar eax, 1
mov esp, ebp
pop ebp
ret
_func1 endp

_func2@12 proc
push ebp
mov ebp, esp
mov eax, [ebp + 8]
sal eax, 1
mov esp, ebp
pop ebp
ret 12
_func2@12 endp

@func3@12 proc
push ebp
mov ebp, esp
 
mov esp, ebp
pop ebp
ret 4
@func3@12 endp

end

