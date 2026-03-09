package com.project.softwarearchi.entity.credential;


import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.model.Group;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class AdminCredential extends Credential {

    public AdminCredential() {
    }

    public AdminCredential(Identity identity){
        super(identity, Group.ADMIN);
    }
}
