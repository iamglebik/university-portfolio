.386
PUBLIC _MassivA@8
PUBLIC _MassivB
PUBLIC MassivC
PUBLIC MassivD
PUBLIC @MassivE@8

.model flat
.data
.code
_MassivA@8 proc
	push ebp
	mov ebp, esp
	
    xor eax, eax
	xor ebx, ebx
	mov esi, [ebp+8]
	dec esi
	mov ecx, [ebp+12]
	xor edi, edi
	cicle :
	mov eax, [ecx + esi*4]
	mov ebx, [ecx + edi*4]
	mov [ecx + edi*4], eax
	mov [ecx+esi*4], ebx
	dec esi
	inc edi
	cmp edi, esi
	jl cicle

	mov esp,ebp
	pop ebp
	ret 8
_MassivA@8	endp

; *********************************************

_MassivB proc
	push ebp
	mov ebp, esp
	xor eax, eax
	xor ebx, ebx
	mov esi, [ebp+8]
	dec esi
	mov ecx, [ebp+12]
	xor edi, edi
	cicle :
	mov eax, [ecx + esi*4]
	mov ebx, [ecx + edi*4]
	mov [ecx + edi*4], eax
	mov [ecx+esi*4], ebx
	dec esi
	inc edi
	cmp edi, esi
	jl cicle
	mov esp,ebp
	pop ebp
	ret
_MassivB	endp
; ***********************************************

MassivC	proc stdcall, n:dword, a:dword
    xor eax, eax
	xor ebx, ebx
	mov esi, n
	dec esi
	mov ecx, a
	xor edi, edi
	cicle :
	mov eax, [ecx + esi*4]
	mov ebx, [ecx + edi*4]
	mov [ecx + edi*4], eax
	mov [ecx+esi*4], ebx
	dec esi
	inc edi
	cmp edi, esi
	jl cicle
	ret 8
MassivC	endp
; **************************************************

MassivD proc C, n:dword, a:dword
	xor eax, eax
	xor ebx, ebx
	mov esi, n
	dec esi
	mov ecx, a
	xor edi, edi
	cicle :
	mov eax, [ecx + esi*4]
	mov ebx, [ecx + edi*4]
	mov [ecx + edi*4], eax
	mov [ecx+esi*4], ebx
	dec esi
	inc edi
	cmp edi, esi
	jl cicle
	ret 
MassivD	endp

; ********************************************************

@MassivE@8 proc
	xor eax, eax
	xor ebx, ebx
	dec ecx
	xor edi, edi
	cicle :
	mov eax, [edx + ecx*4]
	mov ebx, [edx + edi*4]
	mov [edx + edi*4], eax
	mov [edx+ecx*4], ebx
	dec ecx
	inc edi
	cmp edi, ecx
	jl cicle
	ret
@MassivE@8	endp

end
