# SPRING ADVANCED

Spring 심화 코드 개선 과제

## 구현 내용

### 필수 기능

#### Lv 0. 프로젝트 세팅
애플리케이션 실행 시 순차적으로 발생한 설정 에러를 분석해 해결함
- jwt.secret.key 프로퍼티 누락 → src/main/resources/application.properties 생성 및 시크릿 키 추가
- DataSource 설정 누락 → MySQL 연결 설정 추가
- Hibernate 설정 및 DB 미생성 → Hibernate 설정 추가 및 MySQL 데이터베이스 생성

#### Lv 1. ArgumentResolver
- AuthUserArgumentResolver는 구현되어 있었으나 동작하지 않는 문제를 확인
- WebMvcConfig를 추가해 addArgumentResolvers()에서 AuthUserArgumentResolver를 등록

#### Lv 2. 코드 개선
1. **Early Return (AuthService.signup())**
   - 이메일 중복 검사를 passwordEncoder.encode() 위로 이동해, 이미 존재하는 이메일일 때 불필요한 코드가 실행되지 않도록 개선
2. **불필요한 if-else 제거 (WeatherClient.getTodayWeather())**
   - 상태 코드 검증에서 이미 예외를 던져 메서드가 종료되므로, 중첩된 else 블록을 제거
3. **Validation 이동 (UserService.changePassword())**
   - 비밀번호 길이·숫자·대문자 검증을 Service에서 DTO의 @Size, @Pattern 어노테이션으로 이동
   - UserController.changePassword()에 @Valid를 추가해 요청 단계에서 검증되도록 수정

#### Lv 3. N+1 문제 해결 (TodoRepository)
- TodoRepository에서 사용하던 JPQL LEFT JOIN FETCH를 @EntityGraph(attributePaths = {"user"})로 변경

#### Lv 4. 테스트 코드 연습
- **4-1 (PasswordEncoderTest)**: matches(rawPassword, encodedPassword) 인자 순서가 반대로 전달된 부분을 수정
- **4-2-1 (ManagerServiceTest)**: 실제 예외(InvalidRequestException("Todo not found"))와 일치하도록 메서드명과 기대 메시지를 수정
- **4-2-2 (CommentServiceTest)**: 기대 예외 타입을 ServerException에서 InvalidRequestException으로 수정
- **4-2-3 (ManagerService.saveManager())**: todo.getUser()가 null일 때 NPE가 발생하지 않도록 null 체크를 추가

---

### 도전 기능

#### Lv 5. 어드민 API 로깅 (Interceptor & AOP)
대상 컨트롤러 메서드: CommentAdminController.deleteComment(), UserAdminController.changeUserRole()

1. **Interceptor (AdminLoginInterceptor)**
   - JwtFilter에 있던 admin 권한 확인 로직을 Interceptor로 분리해 역할을 나눔
   - WebMvcConfig에 /admin/** 경로로 등록
   - ADMIN 권한이 아닌 요청은 경고 로그와 함께 차단
   - 통과한 요청은 요청 시각과 URL을 로깅
2. **AOP (AdminLogAspect)**
   - spring-boot-starter-aop 의존성을 추가
   - @Around로 두 어드민 권한 요구 메서드를 가져옴
   - HttpServletRequest를 주입받아 ID, 시각, URL을 로깅하고, joinPoint.proceed() 전후로 요청/응답 본문을 기록
   - 값을 JSON 문자열로 조립하여 기록
   - 두 메서드 모두 반환 타입이 void이므로 응답 본문은 null로 기록

#### Lv 6. 직접 정의한 문제와 해결 과정
1. **JwtFilter의 Authorization 헤더 검증 누락으로 인한 500 에러**
   - **문제**: jwtUtil.substringToken()이 try-catch문 바깥에서 호출되어 "Bearer " 접두사가 없는 헤더가 들어오면 ServerException("Not Found Token")이 새어나가 500 에러가 발생했음
   - **해결**: JwtFilter의 헤더 검사 조건에 !bearerJwt.startsWith("Bearer ")를 추가해 401 JSON 응답을 반환하도록 수정
   - **추가 수정**: 처음에 "Bearer"(공백 누락)로 작성해 Bearertoken 같은 값이 통과할 수 있는 문제를 발견해 "Bearer "로 수정
2. **에러 응답 형식 불일치**
   - **문제**: JwtFilter와 GlobalExceptionHandler는 {status, code, message} JSON 형식으로 응답하는 반면, AdminLoginInterceptor는 response.sendError()를 사용해 Spring 기본 에러 형식으로 응답하고 있었음
   - **해결**: ForbiddenException을 추가하고 GlobalExceptionHandler에 @ExceptionHandler(ForbiddenException.class)를 등록해, Interceptor에서도 예외를 던져 동일한 403 JSON 형식으로 통일

#### Lv 7. 테스트 커버리지

![테스트 커버리지](https://leesix.notion.site/image/attachment%3A0b0ac1ce-420c-4686-99fd-35c24f7efaee%3Aimage.png?table=block&id=43f271ac-c494-8000-9565-f117aaacd031&spaceId=881525b6-db87-4836-8ae5-df19e8be47f5&width=690&userId=&cache=v2&imgBuildSrc=requestProxiedImageUrl)