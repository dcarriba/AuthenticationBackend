package com.project.softwarearchi.entity.credential;


import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.model.Group;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("USER")
public class UserCredential extends Credential{

    public UserCredential() {
    }

    public UserCredential(Identity identity){
        super(identity, Group.USER);
    }
}
