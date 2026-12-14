Feature: CRUD de clientes (/api/clientes)

  Background:
    * url karate.properties['baseUrl']
    * def clienteId = 'karate-' + java.util.UUID.randomUUID().toString().substring(0, 8)
    * def identificacion = '' + java.lang.Math.abs(java.util.UUID.randomUUID().getMostSignificantBits() % 10000000000)

  Scenario: Crear, consultar, actualizar, actualizar parcialmente y eliminar un cliente
    Given path 'clientes'
    And request { clienteId: '#(clienteId)', nombre: 'Juan Osorio', genero: 'MASCULINO', edad: 40, identificacion: '#(identificacion)', direccion: '13 junio y Equinoccial', telefono: '098874587', contrasena: '1245', estado: true }
    When method post
    Then status 201
    And match response == { clienteId: '#(clienteId)', nombre: 'Juan Osorio', genero: 'MASCULINO', edad: 40, identificacion: '#(identificacion)', direccion: '13 junio y Equinoccial', telefono: '098874587', estado: true }
    And match response.contrasena == '#notpresent'

    Given path 'clientes', clienteId
    When method get
    Then status 200
    And match response.nombre == 'Juan Osorio'

    Given path 'clientes'
    When method get
    Then status 200
    And match response[*].clienteId contains clienteId

    Given path 'clientes', clienteId
    And request { nombre: 'Juan Osorio', genero: 'MASCULINO', edad: 41, identificacion: '#(identificacion)', direccion: 'Nueva direccion', telefono: '098874587', estado: true }
    When method put
    Then status 200
    And match response.edad == 41
    And match response.direccion == 'Nueva direccion'

    Given path 'clientes', clienteId
    And request { estado: false }
    When method patch
    Then status 200
    And match response.estado == false
    And match response.edad == 41

    Given path 'clientes', clienteId
    When method delete
    Then status 204

    Given path 'clientes', clienteId
    When method get
    Then status 404

  Scenario: Validaciones de entrada devuelven 400 con detalle por campo
    Given path 'clientes'
    And request { clienteId: '', nombre: '' }
    When method post
    Then status 400
    And match response.status == 400
    And match response.errores == '#[_ > 0]'
